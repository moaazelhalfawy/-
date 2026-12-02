package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Book
import com.example.ui.theme.AmiriFontFamily

@Composable
fun ReaderScreen(
  book: Book,
  fontSize: Float,
  onFontSizeChanged: (Float) -> Unit,
  theme: String, // "dark", "light", "sepia"
  onThemeChanged: (String) -> Unit,
  onProgressUpdated: (Int, Int) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler {
    onClose()
  }

  val scrollState = rememberScrollState()

  // Theme colors
  val bgColor = when (theme) {
    "light" -> Color(0xFFFDFBF7)
    "sepia" -> Color(0xFFF4ECD8)
    else -> Color(0xFF110F17)
  }

  val textColor = when (theme) {
    "light" -> Color(0xFF2D2D2D)
    "sepia" -> Color(0xFF433422)
    else -> Color(0xFFF3F4F6)
  }

  val mutedColor = when (theme) {
    "light" -> Color(0xFF6B7280)
    "sepia" -> Color(0xFF8C7B60)
    else -> Color(0xFF9CA3AF)
  }

  Surface(
    modifier = modifier
      .fillMaxSize()
      .testTag("reader_screen"),
    color = bgColor
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {
      // Top bar with close, title, font zoom, theme switch
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        IconButton(onClick = onClose, modifier = Modifier.testTag("close_reader")) {
          Icon(imageVector = Icons.Default.Close, contentDescription = "إغلاق", tint = textColor)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = book.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1
          )
          Text(
            text = "الفصل ${book.currentChapter} من ${book.totalChapters}",
            style = MaterialTheme.typography.labelSmall,
            color = mutedColor
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          // Zoom out
          IconButton(
            onClick = { if (fontSize > 15f) onFontSizeChanged(fontSize - 2f) },
            modifier = Modifier.testTag("font_decrease")
          ) {
            Icon(imageVector = Icons.Default.Remove, contentDescription = "تصغير الخط", tint = textColor)
          }

          // Zoom in
          IconButton(
            onClick = { if (fontSize < 34f) onFontSizeChanged(fontSize + 2f) },
            modifier = Modifier.testTag("font_increase")
          ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "تكبير الخط", tint = textColor)
          }

          // Theme switch
          IconButton(
            onClick = {
              val nextTheme = when (theme) {
                "dark" -> "light"
                "light" -> "sepia"
                else -> "dark"
              }
              onThemeChanged(nextTheme)
            },
            modifier = Modifier.testTag("theme_switch")
          ) {
            Icon(imageVector = Icons.Default.Settings, contentDescription = "تغيير السمة", tint = textColor)
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Thin top progress bar
      val calculatedProgress = if (scrollState.maxValue > 0) {
        (scrollState.value.toFloat() / scrollState.maxValue.toFloat()) * 100f
      } else {
        book.progress.toFloat()
      }

      LinearProgressIndicator(
        progress = { calculatedProgress / 100f },
        modifier = Modifier.fillMaxWidth().height(3.dp),
        color = MaterialTheme.colorScheme.primary,
        trackColor = mutedColor.copy(alpha = 0.2f)
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Content area with Amiri font, max width 620dp, line height 2.05
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .verticalScroll(scrollState),
        contentAlignment = Alignment.TopCenter
      ) {
        Column(
          modifier = Modifier
            .widthIn(max = 620.dp)
            .padding(horizontal = 8.dp, vertical = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = book.textContent,
            fontFamily = AmiriFontFamily,
            fontSize = fontSize.sp,
            lineHeight = (fontSize * 2.05f).sp,
            color = textColor,
            textAlign = TextAlign.Justify,
            modifier = Modifier.testTag("reader_text_content")
          )
        }
      }
    }
  }
}
