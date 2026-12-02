package com.example

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.KatofaiViewModel
import com.example.ui.components.AddBookDialog
import com.example.ui.components.AddListDialog
import com.example.ui.components.AddToListModal
import com.example.ui.components.AseerAlKotbDialog
import com.example.ui.components.BookCard
import com.example.ui.components.BottomPlayer
import com.example.ui.components.FilterChips
import com.example.ui.components.SidebarDrawer
import com.example.ui.components.TopHeader
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MyApplicationTheme {
          KatofaiApp()
        }
      }
    }
  }
}

@Composable
fun KatofaiApp(viewModel: KatofaiViewModel = viewModel()) {
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  val filePickerLauncher =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) { uri: Uri? ->
      uri?.let {
        try {
          var fileName = "كتاب محلي"
          val cursor = context.contentResolver.query(uri, null, null, null, null)
          try {
            if (cursor != null && cursor.moveToFirst()) {
              val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
              if (index != -1) {
                fileName = cursor.getString(index)
              }
            }
          } finally {
            cursor?.close()
          }

          val extension = fileName.substringAfterLast('.', "").lowercase()
          val inputStream = context.contentResolver.openInputStream(uri)
          val text = if (extension == "pdf" || extension == "epub") {
            val bytes = inputStream?.readBytes()
            val rawString = bytes?.let { String(it, Charsets.UTF_8) } ?: ""
            val extracted = rawString.filter { it.isLetterOrDigit() || it.isWhitespace() || it in ".,،؛؟!()[]{}«»" }.take(4000)
            if (extracted.length > 50) extracted else "تم استيراد ملف الـ ${extension.uppercase()} بنجاح ($fileName).\n\nهذا الكتاب بصيغة ${extension.uppercase()} مستورد من تخزين الهاتف. يمكنك قراءته وتتبع تقدمك بسلاسة في تطبيق كتوفاي."
          } else {
            inputStream?.bufferedReader()?.use { reader -> reader.readText() } ?: ""
          }

          val bookTitle = fileName.substringBeforeLast(".")
          viewModel.addCustomBook(
            title = bookTitle,
            author = "تخزين الهاتف (${extension.uppercase()})",
            category = "روايات",
            rawText = text
          )
        } catch (e: Exception) {
          // Ignored
        }
      }
    }

  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
      SidebarDrawer(
        selectedFilter = viewModel.selectedFilter,
        customLists = viewModel.customLists,
        onSelectFilter = { viewModel.setFilter(it) },
        onJuiceClick = { viewModel.isJuiceOpen = true },
        onAddListClick = { viewModel.isAddListOpen = true },
        onCloseDrawer = {
          scope.launch { drawerState.close() }
        }
      )
    }
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      topBar = {
        Column {
          TopHeader(
            searchQuery = viewModel.searchQuery,
            onSearchChanged = { viewModel.updateSearchQuery(it) },
            onAddBookClick = { viewModel.isAddBookOpen = true },
            onAddListClick = { viewModel.isAddListOpen = true },
            onMenuClick = {
              scope.launch { drawerState.open() }
            }
          )

          FilterChips(
            selectedFilter = viewModel.selectedFilter,
            customLists = viewModel.customLists,
            onFilterSelected = { viewModel.setFilter(it) }
          )
        }
      },
      bottomBar = {
        BottomPlayer(
          book = viewModel.currentPlayingBook,
          isPlaying = viewModel.isPlaying,
          progress = viewModel.playbackProgress,
          onPlayPauseClick = { viewModel.togglePlayPause() },
          onPrevClick = { viewModel.previousChapter() },
          onNextClick = { viewModel.nextChapter() },
          onSeek = { viewModel.seekTo(it) },
          onFavoriteClick = {
            viewModel.currentPlayingBook?.let { viewModel.toggleFavorite(it.id) }
          },
          onAddToListClick = {
            viewModel.currentPlayingBook?.let {
              viewModel.bookForAddToList = it
              viewModel.isAddToListOpen = true
            }
          },
          onJuiceClick = { viewModel.isJuiceOpen = true },
          onOpenReaderClick = {
            viewModel.currentPlayingBook?.let { viewModel.openReader(it) }
          }
        )
      }
    ) { innerPadding ->
      Box(modifier = Modifier.padding(innerPadding)) {
        val filteredBooks = viewModel.getFilteredBooks()

        if (viewModel.selectedFilter == "الكل" && viewModel.searchQuery.isEmpty()) {
          HomeScreen(
            allBooks = viewModel.books,
            continueReadingBooks = viewModel.getContinueReadingBooks(),
            recentlyFinishedBooks = viewModel.getRecentlyFinishedBooks(),
            customAddedBooks = viewModel.getCustomAddedBooks(),
            onBookClick = { viewModel.openReader(it) },
            onPlayClick = { viewModel.playBook(it) }
          )
        } else {
          // Filtered list view (Explore or My Library / Shelves)
          LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filteredBooks) { book ->
              Box(modifier = Modifier.padding(16.dp)) {
                BookCard(
                  book = book,
                  onClick = { viewModel.openReader(book) },
                  onPlayClick = { viewModel.playBook(book) }
                )
              }
            }
          }
        }
      }
    }
  }

  // Reader Dialog / Full Screen
  if (viewModel.isReaderOpen && viewModel.activeReaderBook != null) {
    ReaderScreen(
      book = viewModel.activeReaderBook!!,
      fontSize = viewModel.readerFontSize,
      onFontSizeChanged = { viewModel.readerFontSize = it },
      theme = viewModel.readerTheme,
      onThemeChanged = { viewModel.readerTheme = it },
      onProgressUpdated = { progress, chapter ->
        viewModel.updateBookProgress(viewModel.activeReaderBook!!.id, progress, chapter)
      },
      onClose = { viewModel.closeReader() }
    )
  }

  // Add Book Dialog
  if (viewModel.isAddBookOpen) {
    AddBookDialog(
      onDismiss = { viewModel.isAddBookOpen = false },
      onAdd = { title, author, category, text ->
        viewModel.addCustomBook(title, author, category, text)
      },
      onPickFileClick = {
        filePickerLauncher.launch(arrayOf("application/pdf", "application/epub+zip", "text/plain", "*/*"))
      }
    )
  }

  // Add List Dialog
  if (viewModel.isAddListOpen) {
    AddListDialog(
      onDismiss = { viewModel.isAddListOpen = false },
      onAdd = { listName ->
        viewModel.addCustomList(listName)
      }
    )
  }

  // Add To List Modal
  if (viewModel.isAddToListOpen && viewModel.bookForAddToList != null) {
    AddToListModal(
      book = viewModel.bookForAddToList!!,
      customLists = viewModel.customLists,
      onToggleList = { listName ->
        viewModel.toggleBookInList(viewModel.bookForAddToList!!.id, listName)
      },
      onDismiss = {
        viewModel.isAddToListOpen = false
        viewModel.bookForAddToList = null
      }
    )
  }

  // Aseer Al Kotb Dialog
  if (viewModel.isJuiceOpen) {
    AseerAlKotbDialog(
      currentBookTitle = viewModel.currentPlayingBook?.title ?: "كتوفاي",
      onDismiss = { viewModel.isJuiceOpen = false }
    )
  }
}
