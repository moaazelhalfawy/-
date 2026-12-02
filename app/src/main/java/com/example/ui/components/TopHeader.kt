package com.example.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun TopHeader(
  searchQuery: String,
  onSearchChanged: (String) -> Unit,
  onAddBookClick: () -> Unit,
  onAddListClick: () -> Unit,
  onMenuClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    IconButton(
      onClick = onMenuClick,
      modifier = Modifier.testTag("menu_button")
    ) {
      Icon(imageVector = Icons.Default.Menu, contentDescription = "القائمة")
    }

    Spacer(modifier = Modifier.width(8.dp))

    // Search Field
    OutlinedTextField(
      value = searchQuery,
      onValueChange = onSearchChanged,
      modifier = Modifier
        .weight(1f)
        .height(52.dp)
        .testTag("search_input"),
      placeholder = { Text("بحث عن كتاب أو مؤلف...") },
      leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
      shape = RoundedCornerShape(26.dp),
      singleLine = true
    )

    Spacer(modifier = Modifier.width(8.dp))

    // Add Book Button
    FilledTonalButton(
      onClick = onAddBookClick,
      modifier = Modifier.testTag("add_book_button"),
      shape = RoundedCornerShape(20.dp),
      colors = ButtonDefaults.filledTonalButtonColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
      )
    ) {
      Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(4.dp))
      Text("كتاب")
    }

    Spacer(modifier = Modifier.width(4.dp))

    // Add List Button
    FilledTonalButton(
      onClick = onAddListClick,
      modifier = Modifier.testTag("add_list_button"),
      shape = RoundedCornerShape(20.dp)
    ) {
      Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(4.dp))
      Text("قائمة")
    }
  }
}
