package com.example.model

data class Book(
  val id: String,
  val title: String,
  val author: String,
  val category: String, // "روايات" أو "فكر وفلسفة"
  val progress: Int = 0, // 0 إلى 100
  val currentChapter: Int = 1,
  val totalChapters: Int = 12,
  val coverColor1: String,
  val coverColor2: String,
  val textContent: String,
  val isFavorite: Boolean = false,
  val customLists: List<String> = emptyList(),
  val isCustom: Boolean = false
)
