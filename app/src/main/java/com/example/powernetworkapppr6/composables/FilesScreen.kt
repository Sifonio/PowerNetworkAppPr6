package com.example.powernetworkapppr6.composables

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.powernetworkapppr6.data.NetworkRecord
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

/**
 * Заняття №22: Збереження, читання та аналітика даних ЛЕП у форматах CSV та JSON.
 */
@Composable
fun FilesScreen() {
    val context = LocalContext.current
    val csvFile = remember { File(context.filesDir, "network_data.csv") }
    val jsonFile = remember { File(context.filesDir, "network_data.json") }
    val gson = remember { Gson() }

    var selectedFormat by remember { mutableStateOf("CSV") } // CSV або JSON
    var dateInput by remember { mutableStateOf("2026-12-07") }
    var loadInput by remember { mutableStateOf("") }
    var statusInput by remember { mutableStateOf("Штатний") }

    var startDateFilter by remember { mutableStateOf("") }
    var endDateFilter by remember { mutableStateOf("") }
    var sortByLoad by remember { mutableStateOf(false) }

    var records by remember { mutableStateOf(listOf<NetworkRecord>()) }
    var infoMessage by remember { mutableStateOf("") }

    val filteredRecords by remember(records, startDateFilter, endDateFilter, sortByLoad) {
        derivedStateOf {
            records
                .filter { rec ->
                    val afterStart = startDateFilter.isBlank() || rec.date >= startDateFilter
                    val beforeEnd = endDateFilter.isBlank() || rec.date <= endDateFilter
                    afterStart && beforeEnd
                }
                .let { list ->
                    if (sortByLoad) list.sortedByDescending { it.loadMw }
                    else list.sortedBy { it.date }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Аналітика файлів CSV / JSON (Заняття 22)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { selectedFormat = "CSV" },
                enabled = selectedFormat != "CSV",
                modifier = Modifier.weight(1f)
            ) { Text("Формат CSV") }

            Button(
                onClick = { selectedFormat = "JSON" },
                enabled = selectedFormat != "JSON",
                modifier = Modifier.weight(1f)
            ) { Text("Формат JSON") }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = dateInput,
                onValueChange = { dateInput = it },
                label = { Text("Дата (yyyy-MM-dd)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = loadInput,
                onValueChange = { loadInput = it },
                label = { Text("МВт") },
                singleLine = true,
                modifier = Modifier.weight(0.7f)
            )
        }

        if (selectedFormat == "JSON") {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = statusInput,
                onValueChange = { statusInput = it },
                label = { Text("Статус (Штатний / Перевантаження / Ремонт)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = {
                    val loadVal = loadInput.toDoubleOrNull()
                    if (dateInput.isBlank() || loadVal == null) {
                        infoMessage = "Введіть коректну дату та числове значення МВт"
                        return@Button
                    }
                    try {
                        if (selectedFormat == "CSV") {
                            csvFile.appendText("$dateInput,$loadVal\n")
                            infoMessage = "Запис збережено у network_data.csv"
                        } else {
                            val current = loadJsonRecords(jsonFile, gson).toMutableList()
                            current.add(NetworkRecord(dateInput, loadVal, statusInput.ifBlank { "Штатний" }))
                            jsonFile.writeText(gson.toJson(current))
                            infoMessage = "Запис збережено у network_data.json"
                        }
                        loadInput = ""
                    } catch (e: Exception) {
                        infoMessage = "Помилка запису: ${e.localizedMessage}"
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Зберегти") }

            Button(
                onClick = {
                    try {
                        records = if (selectedFormat == "CSV") {
                            loadCsvRecords(csvFile)
                        } else {
                            loadJsonRecords(jsonFile, gson)
                        }
                        infoMessage = "Завантажено записів ($selectedFormat): ${records.size}"
                    } catch (e: Exception) {
                        infoMessage = "Помилка читання: ${e.localizedMessage}"
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Завантажити") }

            Button(
                onClick = {
                    val target = if (selectedFormat == "CSV") csvFile else jsonFile
                    if (target.exists()) target.delete()
                    records = emptyList()
                    infoMessage = "Файл $selectedFormat видалено"
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Видалити") }
        }

        if (infoMessage.isNotBlank()) {
            Text(
                text = infoMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Фільтр за датою та сортування
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = startDateFilter,
                onValueChange = { startDateFilter = it },
                label = { Text("Від дати") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = endDateFilter,
                onValueChange = { endDateFilter = it },
                label = { Text("До дати") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(onClick = { sortByLoad = !sortByLoad }) {
                Text(if (sortByLoad) "МВт ↓" else "Дата ↑")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Графік на основі завантажених та відфільтрованих даних
        if (filteredRecords.size >= 2) {
            SimpleLoadLineChart(
                records = filteredRecords,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(filteredRecords) { rec ->
                Text(
                    text = "${rec.date} | ${rec.loadMw} МВт | ${rec.status}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                HorizontalDivider()
            }
        }
    }
}

private fun loadCsvRecords(file: File): List<NetworkRecord> {
    if (!file.exists()) return emptyList()
    return file.readLines().mapNotNull { line ->
        val parts = line.split(",")
        if (parts.size >= 2) {
            val load = parts[1].toDoubleOrNull() ?: return@mapNotNull null
            NetworkRecord(date = parts[0].trim(), loadMw = load)
        } else null
    }
}

private fun loadJsonRecords(file: File, gson: Gson): List<NetworkRecord> {
    if (!file.exists()) return emptyList()
    val content = file.readText()
    if (content.isBlank()) return emptyList()
    val listType = object : TypeToken<List<NetworkRecord>>() {}.type
    return gson.fromJson(content, listType) ?: emptyList()
}

@Composable
private fun SimpleLoadLineChart(records: List<NetworkRecord>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.error
    Canvas(modifier = modifier.padding(8.dp)) {
        val maxVal = (records.maxOfOrNull { it.loadMw } ?: 1.0).coerceAtLeast(1.0)
        val stepX = size.width / (records.size - 1).coerceAtLeast(1)
        val path = Path()

        records.forEachIndexed { index, rec ->
            val x = index * stepX
            val y = size.height - ((rec.loadMw / maxVal).toFloat() * size.height)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(color = pointColor, radius = 6f, center = Offset(x, y))
        }

        drawPath(path = path, color = lineColor, style = Stroke(width = 5f))
    }
}

