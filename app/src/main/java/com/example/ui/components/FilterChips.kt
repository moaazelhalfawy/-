package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChips(
  selectedFilter: String,
  customLists: List<String>,
  onFilterSelected: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val standardFilters = listOf("الكل", "روايات", "فكر وفلسفة", "المفضلة")
  val allFilters = standardFilters + customLists
  val scrollState = rememberScrollState()

  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    allFilters.forEach { filter ->
      val isSelected = selectedFilter == filter
      FilterChip(
        selected = isSelected,
        onClick = { onFilterSelected(filter) },
        label = { Text(filter) },
        modifier = Modifier.testTag("filter_chip_$filter"),
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.primary,
          selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        )
      )
    }
  }
}
