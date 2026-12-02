package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookRepository
import com.example.model.Book
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class KatofaiViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = BookRepository(application)

  var books by mutableStateOf<List<Book>>(emptyList())
    private set

  var customLists by mutableStateOf<List<String>>(emptyList())
    private set

  var searchQuery by mutableStateOf("")
  var selectedFilter by mutableStateOf("الكل") // الكل، روايات، فكر وفلسفة، المفضلة، أو اسم قائمة

  var currentPlayingBook by mutableStateOf<Book?>(null)
    private set

  var isPlaying by mutableStateOf(false)
    private set

  var playbackProgress by mutableStateOf(0f)
    private set

  var isReaderOpen by mutableStateOf(false)
    private set

  var activeReaderBook by mutableStateOf<Book?>(null)
    private set

  var readerFontSize by mutableStateOf(18f)

  var readerTheme by mutableStateOf("dark") // dark, light, sepia

  // Modals
  var isAddBookOpen by mutableStateOf(false)
  var isAddListOpen by mutableStateOf(false)
  var isAddToListOpen by mutableStateOf(false)
  var bookForAddToList by mutableStateOf<Book?>(null)
  var isJuiceOpen by mutableStateOf(false)
  var isDrawerOpen by mutableStateOf(false)

  private var playJob: Job? = null

  init {
    books = repository.getInitialBooks()
    customLists = repository.getCustomLists()
    if (books.isNotEmpty()) {
      currentPlayingBook = books.first()
      playbackProgress = books.first().progress.toFloat()
    }
  }

  fun updateSearchQuery(query: String) {
    searchQuery = query
  }

  fun setFilter(filter: String) {
    selectedFilter = filter
  }

  fun playBook(book: Book) {
    currentPlayingBook = book
    playbackProgress = book.progress.toFloat()
    isPlaying = true
    startPlaybackTimer()
  }

  fun togglePlayPause() {
    isPlaying = !isPlaying
    if (isPlaying) {
      startPlaybackTimer()
    } else {
      playJob?.cancel()
    }
  }

  fun seekTo(progress: Float) {
    playbackProgress = progress.coerceIn(0f, 100f)
    currentPlayingBook?.let { book ->
      val updated = book.copy(progress = playbackProgress.toInt())
      updateBook(updated)
    }
  }

  private fun startPlaybackTimer() {
    playJob?.cancel()
    playJob =
      viewModelScope.launch {
        while (isPlaying) {
          delay(1500L) // 1.5 seconds per 1%
          if (playbackProgress < 100f) {
            playbackProgress += 1f
            currentPlayingBook?.let { book ->
              val updated = book.copy(progress = playbackProgress.toInt())
              updateBook(updated)
            }
          } else {
            isPlaying = false
            break
          }
        }
      }
  }

  fun previousChapter() {
    currentPlayingBook?.let { book ->
      if (book.currentChapter > 1) {
        val updated = book.copy(currentChapter = book.currentChapter - 1)
        updateBook(updated)
        currentPlayingBook = updated
      }
    }
  }

  fun nextChapter() {
    currentPlayingBook?.let { book ->
      if (book.currentChapter < book.totalChapters) {
        val updated = book.copy(currentChapter = book.currentChapter + 1)
        updateBook(updated)
        currentPlayingBook = updated
      }
    }
  }

  fun openReader(book: Book) {
    activeReaderBook = book
    isReaderOpen = true
    // Also set as current playing
    if (currentPlayingBook?.id != book.id) {
      currentPlayingBook = book
      playbackProgress = book.progress.toFloat()
    }
  }

  fun closeReader() {
    isReaderOpen = false
    activeReaderBook = null
  }

  fun toggleFavorite(bookId: String) {
    books =
      books.map {
        if (it.id == bookId) {
          val toggled = it.copy(isFavorite = !it.isFavorite)
          if (currentPlayingBook?.id == bookId) currentPlayingBook = toggled
          if (activeReaderBook?.id == bookId) activeReaderBook = toggled
          toggled
        } else {
          it
        }
      }
    repository.saveBooks(books)
  }

  fun updateBookProgress(bookId: String, newProgress: Int, newChapter: Int) {
    books =
      books.map {
        if (it.id == bookId) {
          val updated = it.copy(progress = newProgress.coerceIn(0, 100), currentChapter = newChapter)
          if (currentPlayingBook?.id == bookId) {
            currentPlayingBook = updated
            playbackProgress = updated.progress.toFloat()
          }
          updated
        } else {
          it
        }
      }
    repository.saveBooks(books)
  }

  private fun updateBook(updatedBook: Book) {
    books = books.map { if (it.id == updatedBook.id) updatedBook else it }
    repository.saveBooks(books)
  }

  fun addCustomBook(title: String, author: String, category: String, rawText: String) {
    // Sanitize text from < > & "
    val cleanText =
      rawText
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .ifEmpty {
          "هذا نص تجريبي افتتاحي للكتاب المضاف حديثاً. يمكنك الاستمتاع بالقراءة والتفاعل مع واجهة كتوفاي المميزة."
        }

    val newBook =
      Book(
        id = "custom_${System.currentTimeMillis()}",
        title = title.ifEmpty { "كتاب بدون عنوان" },
        author = author.ifEmpty { "مؤلف مجهول" },
        category = category,
        progress = 0,
        currentChapter = 1,
        totalChapters = 10,
        coverColor1 = "#1e1b4b",
        coverColor2 = "#f59e0b",
        textContent = cleanText,
        isCustom = true
      )

    books = listOf(newBook) + books
    repository.saveBooks(books)
    playBook(newBook)
  }

  fun addCustomList(listName: String) {
    val trimmed = listName.take(30).trim()
    if (trimmed.isNotEmpty() && !customLists.contains(trimmed)) {
      customLists = customLists + trimmed
      repository.saveCustomLists(customLists)
    }
  }

  fun toggleBookInList(bookId: String, listName: String) {
    books =
      books.map { book ->
        if (book.id == bookId) {
          val updatedLists =
            if (book.customLists.contains(listName)) {
              book.customLists - listName
            } else {
              book.customLists + listName
            }
          book.copy(customLists = updatedLists)
        } else {
          book
        }
      }
    repository.saveBooks(books)
  }

  fun getFilteredBooks(): List<Book> {
    val query = searchQuery.trim()
    val base =
      if (query.isEmpty()) {
        books
      } else {
        books.filter {
          it.title.contains(query, ignoreCase = true) ||
            it.author.contains(query, ignoreCase = true)
        }
      }

    return when (selectedFilter) {
      "الكل" -> base
      "روايات" -> base.filter { it.category == "روايات" }
      "فكر وفلسفة" -> base.filter { it.category == "فكر وفلسفة" }
      "المفضلة" -> base.filter { it.isFavorite }
      else -> {
        // Custom list
        base.filter { it.customLists.contains(selectedFilter) }
      }
    }
  }

  fun getContinueReadingBooks(): List<Book> {
    return books.filter { it.progress > 0 && it.progress < 100 }
  }

  fun getRecentlyFinishedBooks(): List<Book> {
    return books.filter { it.progress >= 100 }
  }

  fun getCustomAddedBooks(): List<Book> {
    return books.filter { it.isCustom }
  }
}
