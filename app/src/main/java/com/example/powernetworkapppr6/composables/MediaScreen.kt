package com.example.powernetworkapppr6.composables

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import java.text.SimpleDateFormat
import java.util.*

private data class NetworkMediaItem(
    val id: Long,
    val type: String, // "Фото" або "Документ"
    val uri: Uri,
    val name: String,
    val addedAt: Long
)

/**
 * Заняття №23: Робота з фотографіями та технічною документацією об'єктів ЛЕП.
 */
@Composable
fun MediaScreen() {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    var files by remember { mutableStateOf(listOf<NetworkMediaItem>()) }
    var filterType by remember { mutableStateOf("Всі") }
    var sortOption by remember { mutableStateOf("Дата") }

    var previewPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var itemToRename by remember { mutableStateOf<NetworkMediaItem?>(null) }
    var newNameText by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val now = System.currentTimeMillis()
            files = files + NetworkMediaItem(now, "Фото", it, resolveFileName(context, it), now)
        }
    }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val now = System.currentTimeMillis()
            files = files + NetworkMediaItem(now, "Документ", it, resolveFileName(context, it), now)
        }
    }

    val displayedFiles = remember(files, filterType, sortOption) {
        files
            .filter { filterType == "Всі" || it.type == filterType }
            .let { list ->
                if (sortOption == "Тип") list.sortedBy { it.type }
                else list.sortedByDescending { it.addedAt }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Фото та документи ЛЕП (Заняття 23)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { photoPicker.launch("image/*") },
                modifier = Modifier.weight(1f)
            ) { Text("Додати фото") }

            Button(
                onClick = { docPicker.launch("*/*") },
                modifier = Modifier.weight(1f)
            ) { Text("Додати документ") }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Всі", "Фото", "Документ").forEach { option ->
                FilterChip(
                    selected = filterType == option,
                    onClick = { filterType = option },
                    label = { Text(option) }
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            OutlinedButton(onClick = { sortOption = if (sortOption == "Дата") "Тип" else "Дата" }) {
                Text("Сорт: $sortOption")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(displayedFiles, key = { it.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.type == "Фото") {
                            Image(
                                painter = rememberAsyncImagePainter(item.uri),
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clickable { previewPhotoUri = item.uri }
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    if (item.type == "Фото") {
                                        previewPhotoUri = item.uri
                                    } else {
                                        openDocument(context, item.uri)
                                    }
                                }
                        ) {
                            Text(item.name, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${item.type} | ${dateFormat.format(Date(item.addedAt))}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        TextButton(onClick = {
                            itemToRename = item
                            newNameText = item.name
                        }) {
                            Text("Змінити")
                        }
                    }
                }
            }
        }
    }

    // Повноекранний перегляд фото
    previewPhotoUri?.let { uri ->
        Dialog(onDismissRequest = { previewPhotoUri = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .background(Color.Black)
                    .clickable { previewPhotoUri = null },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Перегляд фото об'єкта",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    // Діалог редагування назви файлу
    itemToRename?.let { target ->
        AlertDialog(
            onDismissRequest = { itemToRename = null },
            title = { Text("Редагувати назву файлу") },
            text = {
                OutlinedTextField(
                    value = newNameText,
                    onValueChange = { newNameText = it },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newNameText.isNotBlank()) {
                        files = files.map {
                            if (it.id == target.id) it.copy(name = newNameText.trim()) else it
                        }
                    }
                    itemToRename = null
                }) { Text("Зберегти") }
            },
            dismissButton = {
                TextButton(onClick = { itemToRename = null }) { Text("Скасувати") }
            }
        )
    }
}

private fun openDocument(context: Context, uri: Uri) {
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, context.contentResolver.getType(uri) ?: "*/*")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Не знайдено застосунок для відкриття цього документа", Toast.LENGTH_SHORT).show()
    }
}

private fun resolveFileName(context: Context, uri: Uri): String {
    var result: String? = null
    context.contentResolver.query(uri, arrayOf("_display_name"), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val idx = cursor.getColumnIndex("_display_name")
            if (idx != -1) result = cursor.getString(idx)
        }
    }
    return result ?: uri.lastPathSegment ?: "Файл_ЛЕП"
}