package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Book
import com.example.ui.components.BookCard
import com.example.ui.theme.AmiriFontFamily

@Composable
fun HomeScreen(
  allBooks: List<Book>,
  continueReadingBooks: List<Book>,
  recentlyFinishedBooks: List<Book>,
  customAddedBooks: List<Book>,
  onBookClick: (Book) -> Unit,
  onPlayClick: (Book) -> Unit,
  modifier: Modifier = Modifier
) {
  val scrollState = rememberScrollState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(16.dp)
      .testTag("home_screen")
  ) {
    // Greeting
    Text(
      text = "أهلًا بعودتك، استمتع برحلتك القرائية",
      fontFamily = AmiriFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 24.sp,
      color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Mini Grid of last 6 books in progress or default
    val quickResume = continueReadingBooks.ifEmpty { allBooks.take(6) }
    if (quickResume.isNotEmpty()) {
      Text(
        text = "متابعة القراءة",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 8.dp)
      )

      // Horizontal Shelf for continue reading
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        quickResume.forEach { book ->
          BookCard(
            book = book,
            onClick = { onBookClick(book) },
            onPlayClick = { onPlayClick(book) }
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }

    // Shelf 2: روايات تستحق الوقت (Novels)
    val novels = allBooks.filter { it.category == "روايات" }
    if (novels.isNotEmpty()) {
      BookShelf(
        title = "روايات تستحق الوقت",
        books = novels,
        onBookClick = onBookClick,
        onPlayClick = onPlayClick
      )
      Spacer(modifier = Modifier.height(24.dp))
    }

    // Shelf 3: فكر وفلسفة (Thought & Philosophy)
    val philosophy = allBooks.filter { it.category == "فكر وفلسفة" }
    if (philosophy.isNotEmpty()) {
      BookShelf(
        title = "فكر وفلسفة",
        books = philosophy,
        onBookClick = onBookClick,
        onPlayClick = onPlayClick
      )
      Spacer(modifier = Modifier.height(24.dp))
    }

    // Shelf 4: أنهيتها مؤخرًا (Recently Finished)
    if (recentlyFinishedBooks.isNotEmpty()) {
      BookShelf(
        title = "أنهيتها مؤخرًا",
        books = recentlyFinishedBooks,
        onBookClick = onBookClick,
        onPlayClick = onPlayClick
      )
      Spacer(modifier = Modifier.height(24.dp))
    }

    // Shelf 5: أضفتها أنت (Custom Added)
    if (customAddedBooks.isNotEmpty()) {
      BookShelf(
        title = "أضفتها أنت",
        books = customAddedBooks,
        onBookClick = onBookClick,
        onPlayClick = onPlayClick
      )
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun BookShelf(
  title: String,
  books: List<Book>,
  onBookClick: (Book) -> Unit,
  onPlayClick: (Book) -> Unit
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(bottom = 8.dp)
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      books.forEach { book ->
        BookCard(
          book = book,
          onClick = { onBookClick(book) },
          onPlayClick = { onPlayClick(book) }
        )
      }
    }
  }
}
