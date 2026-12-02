package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Book

@Composable
fun AddBookDialog(
  onDismiss: () -> Unit,
  onAdd: (String, String, String, String) -> Unit,
  onPickFileClick: () -> Unit
) {
  var title by remember { mutableStateOf("") }
  var author by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("روايات") }
  var rawText by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("إضافة كتاب جديد") },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("عنوان الكتاب") },
          modifier = Modifier.fillMaxWidth().testTag("input_book_title"),
          singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = author,
          onValueChange = { author = it },
          label = { Text("المؤلف") },
          modifier = Modifier.fillMaxWidth().testTag("input_book_author"),
          singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = category,
          onValueChange = { category = it },
          label = { Text("التصنيف (روايات / فكر وفلسفة)") },
          modifier = Modifier.fillMaxWidth().testTag("input_book_category"),
          singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = rawText,
          onValueChange = { rawText = it },
          label = { Text("النص الاختياري للقارئ") },
          modifier = Modifier.fillMaxWidth().height(100.dp).testTag("input_book_text")
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
          onClick = {
            onDismiss()
            onPickFileClick()
          },
          modifier = Modifier.fillMaxWidth().testTag("pick_file_button")
        ) {
          Text("اختر ملف نصي من تخزين الهاتف (.txt)")
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onAdd(title, author, category, rawText)
          onDismiss()
        },
        modifier = Modifier.testTag("confirm_add_book")
      ) {
        Text("إضافة ونشر")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("إلغاء")
      }
    }
  )
}

@Composable
fun AddListDialog(
  onDismiss: () -> Unit,
  onAdd: (String) -> Unit
) {
  var listName by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("إنشاء قائمة قراءة جديدة") },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = listName,
          onValueChange = { if (it.length <= 30) listName = it },
          label = { Text("اسم القائمة (أقصى 30 حرفًا)") },
          modifier = Modifier.fillMaxWidth().testTag("input_list_name"),
          singleLine = true
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onAdd(listName)
          onDismiss()
        },
        modifier = Modifier.testTag("confirm_add_list")
      ) {
        Text("إنشاء")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("إلغاء")
      }
    }
  )
}

@Composable
fun AddToListModal(
  book: Book,
  customLists: List<String>,
  onToggleList: (String) -> Unit,
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("إضافة الكتاب إلى قوائمك") },
    text = {
      LazyColumn(modifier = Modifier.fillMaxWidth()) {
        items(customLists) { listName ->
          val isInList = book.customLists.contains(listName)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onToggleList(listName) }
              .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Checkbox(
              checked = isInList,
              onCheckedChange = { onToggleList(listName) }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = listName, fontSize = 16.sp)
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = onDismiss) {
        Text("تم")
      }
    }
  )
}

@Composable
fun AseerAlKotbDialog(
  currentBookTitle: String,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val encodedTitle = Uri.encode(currentBookTitle)
  val googleSearchUri = Uri.parse("https://www.google.com/search?q=site:aseeralkotb.com+$encodedTitle")
  val aseerWebUri = Uri.parse("https://www.aseeralkotb.com")
  val appStoreUri = Uri.parse("https://apps.apple.com/app/id1573588874")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("عصير الكتب") },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text("استكشف عالم الكتب والمراجعات عبر الروابط الرسمية:")
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
          onClick = {
            val intent = Intent(Intent.ACTION_VIEW, googleSearchUri)
            context.startActivity(intent)
          },
          modifier = Modifier.fillMaxWidth().testTag("juice_google_search")
        ) {
          Text("بحث جوجل: كتاب الحالي في عصير الكتب")
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
          onClick = {
            val intent = Intent(Intent.ACTION_VIEW, aseerWebUri)
            context.startActivity(intent)
          },
          modifier = Modifier.fillMaxWidth().testTag("juice_website")
        ) {
          Text("موقع عصير الكتب الرسمي")
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
          onClick = {
            val intent = Intent(Intent.ACTION_VIEW, appStoreUri)
            context.startActivity(intent)
          },
          modifier = Modifier.fillMaxWidth().testTag("juice_appstore")
        ) {
          Text("تطبيق عصير الكتب على App Store")
        }
      }
    },
    confirmButton = {
      Button(onClick = onDismiss) {
        Text("إغلاق")
      }
    }
  )
}
