package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily

@Composable
fun SidebarDrawer(
  selectedFilter: String,
  customLists: List<String>,
  onSelectFilter: (String) -> Unit,
  onJuiceClick: () -> Unit,
  onAddListClick: () -> Unit,
  onCloseDrawer: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxHeight()
      .width(280.dp)
      .background(MaterialTheme.colorScheme.surface)
      .padding(16.dp)
      .testTag("sidebar_drawer")
  ) {
    // App Title
    Text(
      text = "كتوفاي",
      fontFamily = AmiriFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 28.sp,
      color = MaterialTheme.colorScheme.primary,
      modifier = Modifier.padding(vertical = 16.dp)
    )

    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
    Spacer(modifier = Modifier.height(16.dp))

    // Main Navigation
    SidebarItem(
      icon = Icons.Default.Home,
      title = "الرئيسية",
      isSelected = selectedFilter == "الكل",
      onClick = {
        onSelectFilter("الكل")
        onCloseDrawer()
      }
    )

    SidebarItem(
      icon = Icons.Default.Search,
      title = "استكشاف",
      isSelected = false,
      onClick = {
        onSelectFilter("الكل")
        onCloseDrawer()
      }
    )

    SidebarItem(
      icon = Icons.Default.Book,
      title = "مكتبتي",
      isSelected = selectedFilter == "المفضلة",
      onClick = {
        onSelectFilter("المفضلة")
        onCloseDrawer()
      }
    )

    SidebarItem(
      icon = Icons.Default.PlayArrow,
      title = "عصير الكتب",
      isSelected = false,
      onClick = {
        onJuiceClick()
        onCloseDrawer()
      }
    )

    Spacer(modifier = Modifier.height(16.dp))
    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = "الرفوف",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
    )

    SidebarItem(
      icon = Icons.Default.Favorite,
      title = "المفضلة",
      isSelected = selectedFilter == "المفضلة",
      onClick = {
        onSelectFilter("المفضلة")
        onCloseDrawer()
      }
    )

    SidebarItem(
      icon = Icons.Default.List,
      title = "روايات",
      isSelected = selectedFilter == "روايات",
      onClick = {
        onSelectFilter("روايات")
        onCloseDrawer()
      }
    )

    SidebarItem(
      icon = Icons.Default.List,
      title = "فكر وفلسفة",
      isSelected = selectedFilter == "فكر وفلسفة",
      onClick = {
        onSelectFilter("فكر وفلسفة")
        onCloseDrawer()
      }
    )

    Spacer(modifier = Modifier.height(16.dp))
    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "قوائم المستخدم",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(1f)
      )
      Icon(
        imageVector = Icons.Default.Add,
        contentDescription = "إضافة قائمة",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .clickable(onClick = onAddListClick)
          .testTag("sidebar_add_list")
      )
    }

    LazyColumn(modifier = Modifier.weight(1f)) {
      items(customLists) { listName ->
        SidebarItem(
          icon = Icons.Default.List,
          title = listName,
          isSelected = selectedFilter == listName,
          onClick = {
            onSelectFilter(listName)
            onCloseDrawer()
          }
        )
      }
    }
  }
}

@Composable
fun SidebarItem(
  icon: ImageVector,
  title: String,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.medium)
      .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else androidx.compose.ui.graphics.Color.Transparent)
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    )
    Spacer(modifier = Modifier.width(16.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
      color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    )
  }
}
