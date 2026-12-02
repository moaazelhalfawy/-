package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Book
import com.example.ui.theme.AmiriFontFamily

@Composable
fun BookCard(
  book: Book,
  onClick: () -> Unit,
  onPlayClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  var isHovered by remember { mutableStateOf(false) }

  val color1 = try { Color(android.graphics.Color.parseColor(book.coverColor1)) } catch (e: Exception) { Color(0xFF3B1E54) }
  val color2 = try { Color(android.graphics.Color.parseColor(book.coverColor2)) } catch (e: Exception) { Color(0xFF854F6C) }

  Card(
    modifier = modifier
      .width(150.dp)
      .clickable(onClick = onClick)
      .testTag("book_card_${book.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
    ),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      // Cover Box with Glassmorphism
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(180.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Brush.linearGradient(listOf(color1, color2)))
          .clickable(onClick = onPlayClick)
      ) {
        // Decorative frosted glass circle
        Box(
          modifier = Modifier
            .size(90.dp)
            .align(Alignment.TopEnd)
            .offset(x = 20.dp, y = (-20).dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.2f))
        )

        // Book Title inside cover
        Text(
          text = book.title,
          fontFamily = AmiriFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = Color.White,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier
            .align(Alignment.Center)
            .padding(12.dp)
        )

        // Glass Play Button Overlay
        Box(
          modifier = Modifier
            .size(40.dp)
            .align(Alignment.BottomEnd)
            .padding(8.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f))
            .testTag("play_button_${book.id}"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "تشغيل",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(24.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = book.title,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      Text(
        text = book.author,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}
