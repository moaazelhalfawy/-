package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
fun BottomPlayer(
  book: Book?,
  isPlaying: Boolean,
  progress: Float,
  onPlayPauseClick: () -> Unit,
  onPrevClick: () -> Unit,
  onNextClick: () -> Unit,
  onSeek: (Float) -> Unit,
  onFavoriteClick: () -> Unit,
  onAddToListClick: () -> Unit,
  onJuiceClick: () -> Unit,
  onOpenReaderClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  if (book == null) return

  val color1 = try { Color(android.graphics.Color.parseColor(book.coverColor1)) } catch (e: Exception) { Color(0xFF3B1E54) }
  val color2 = try { Color(android.graphics.Color.parseColor(book.coverColor2)) } catch (e: Exception) { Color(0xFF854F6C) }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("bottom_player"),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
    tonalElevation = 12.dp,
    shadowElevation = 16.dp
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      // Progress bar clickable
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = "${progress.toInt()}%",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary
        )

        // Linear progress bar simulating click/drag
        Box(
          modifier = Modifier
            .weight(1f)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .clickable {
              val nextP = if (progress >= 100f) 0f else progress + 10f
              onSeek(nextP)
            }
            .testTag("progress_bar")
        ) {
          LinearProgressIndicator(
            progress = { progress / 100f },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
          )
        }

        Text(
          text = "الفصل ${book.currentChapter}/${book.totalChapters}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        // Right: Mini cover, title, author
        Row(
          modifier = Modifier
            .weight(1f)
            .clickable(onClick = onOpenReaderClick)
            .testTag("player_book_info"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(Brush.linearGradient(listOf(color1, color2)))
          )

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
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

        // Center: Controls (Prev, Play/Pause, Next)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          IconButton(onClick = onPrevClick, modifier = Modifier.testTag("prev_chapter")) {
            Icon(imageVector = Icons.Default.SkipPrevious, contentDescription = "الفصل السابق")
          }

          IconButton(
            onClick = onPlayPauseClick,
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary)
              .testTag("play_pause_button")
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Default.Refresh else Icons.Default.PlayArrow,
              contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
              tint = MaterialTheme.colorScheme.onPrimary
            )
          }

          IconButton(onClick = onNextClick, modifier = Modifier.testTag("next_chapter")) {
            Icon(imageVector = Icons.Default.SkipNext, contentDescription = "الفصل التالي")
          }
        }

        // Left: Actions (Favorite, Add to List, Juice, Open Reader)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.End
        ) {
          IconButton(onClick = onFavoriteClick, modifier = Modifier.testTag("player_favorite")) {
            Icon(
              imageVector = if (book.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
              contentDescription = "مفضلة",
              tint = if (book.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
            )
          }

          IconButton(onClick = onAddToListClick, modifier = Modifier.testTag("player_add_list")) {
            Icon(imageVector = Icons.Default.Menu, contentDescription = "إضافة لقائمة")
          }

          IconButton(onClick = onJuiceClick, modifier = Modifier.testTag("player_juice")) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "عصير الكتب")
          }
        }
      }
    }
  }
}
