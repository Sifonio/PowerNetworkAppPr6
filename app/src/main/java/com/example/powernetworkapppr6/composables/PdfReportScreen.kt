package com.example.powernetworkapppr6.composables

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

@Composable
fun PdfReportScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pointsCount by remember { mutableStateOf("10") }
    var maxLoadMw by remember { mutableStateOf("500") }
    var minTempC by remember { mutableStateOf("25") }
    var isGenerating by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Генерація PDF-звіту мережі (Заняття 24)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = pointsCount,
            onValueChange = { pointsCount = it },
            label = { Text("Кількість замірів (точок)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = maxLoadMw,
            onValueChange = { maxLoadMw = it },
            label = { Text("Максимальне навантаження (МВт)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = minTempC,
            onValueChange = { minTempC = it },
            label = { Text("Мінімальна температура проводу (°C)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                scope.launch {
                    isGenerating = true
                    statusMessage = "Формування багатосторінкового PDF..."
                    val pts = (pointsCount.toIntOrNull() ?: 10).coerceIn(3, 20)
                    val maxL = (maxLoadMw.toIntOrNull() ?: 500).coerceAtLeast(50)
                    val minT = minTempC.toIntOrNull() ?: 25

                    val resultPath = withContext(Dispatchers.IO) {
                        generateNetworkPdfReport(context, pts, maxL, minT)
                    }
                    isGenerating = false
                    statusMessage = if (resultPath != null) {
                        "PDF успішно збережено:\n$resultPath"
                    } else {
                        "Помилка при створенні PDF-документа"
                    }
                }
            },
            enabled = !isGenerating,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Згенерувати 3-сторінковий PDF")
        }

        if (isGenerating) {
            CircularProgressIndicator()
        }

        if (statusMessage.isNotBlank()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = statusMessage,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun generateNetworkPdfReport(
    context: Context,
    points: Int,
    maxLoad: Int,
    minTemp: Int
): String? {
    val pdf = PdfDocument()
    return try {
        val pageWidth = 595
        val pageHeight = 842

        val titlePaint = Paint().apply {
            color = AndroidColor.BLACK
            textSize = 18f
            isFakeBoldText = true
        }
        val textPaint = Paint().apply {
            color = AndroidColor.DKGRAY
            textSize = 12f
        }
        val borderPaint = Paint().apply {
            color = AndroidColor.GRAY
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val chartLinePaint = Paint().apply {
            color = AndroidColor.BLUE
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        val dotPaint = Paint().apply {
            color = AndroidColor.RED
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val baseTime = System.currentTimeMillis()
        val rows = (0 until points).map { idx ->
            val timeStr = timeFmt.format(Date(baseTime + idx * 3_600_000L))
            val loadVal = Random.nextInt(maxLoad / 3, maxLoad + 1)
            val tempVal = Random.nextInt(minTemp, minTemp + 25)
            Triple(timeStr, loadVal, tempVal)
        }

        val page1 = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
        val c1 = page1.canvas
        c1.drawText("Звіт: Мережа передачі електроенергії", 40f, 50f, titlePaint)
        c1.drawText("Таблиця основних показників ЛЕП за розрахунковий період", 40f, 75f, textPaint)

        var y = 110f
        val rowHeight = 28f
        c1.drawRect(40f, y, 555f, y + rowHeight, borderPaint)
        c1.drawText("Час", 55f, y + 18f, titlePaint.apply { textSize = 12f })
        c1.drawText("Навантаження (МВт)", 210f, y + 18f, titlePaint)
        c1.drawText("Температура проводу (°C)", 390f, y + 18f, titlePaint)
        y += rowHeight

        rows.forEach { (time, load, temp) ->
            c1.drawRect(40f, y, 555f, y + rowHeight, borderPaint)
            c1.drawText(time, 55f, y + 18f, textPaint)
            c1.drawText("$load МВт", 210f, y + 18f, textPaint)
            c1.drawText("$temp °C", 390f, y + 18f, textPaint)
            y += rowHeight
        }
        c1.drawText("Сторінка 1 / 3", 480f, 815f, textPaint)
        pdf.finishPage(page1)

        val page2 = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create())
        val c2 = page2.canvas
        titlePaint.textSize = 16f
        c2.drawText("Графік навантаження ліній електропередач (МВт)", 40f, 55f, titlePaint)

        val chartLeft = 60f
        val chartTop = 110f
        val chartRight = 540f
        val chartBottom = 460f
        c2.drawRect(chartLeft, chartTop, chartRight, chartBottom, borderPaint)

        val stepX = (chartRight - chartLeft) / (rows.size - 1).coerceAtLeast(1)
        var prevX = 0f
        var prevY = 0f
        rows.forEachIndexed { i, (time, load, _) ->
            val px = chartLeft + i * stepX
            val py = chartBottom - ((load.toFloat() / maxLoad) * (chartBottom - chartTop - 20f))
            if (i > 0) c2.drawLine(prevX, prevY, px, py, chartLinePaint)
            c2.drawCircle(px, py, 5f, dotPaint)
            c2.drawText(load.toString(), px - 10f, py - 10f, textPaint)
            c2.drawText(time, px - 12f, chartBottom + 18f, textPaint)
            prevX = px
            prevY = py
        }
        c2.drawText("Сторінка 2 / 3", 480f, 815f, textPaint)
        pdf.finishPage(page2)

        val page3 = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 3).create())
        val c3 = page3.canvas
        val avgLoad = rows.map { it.second }.average()
        val peakLoad = rows.maxOf { it.second }
        val maxTempFound = rows.maxOf { it.third }

        c3.drawText("Аналітичні висновки по електромережі", 40f, 55f, titlePaint)
        c3.drawText("- Кількість проаналізованих точок: $points", 40f, 100f, textPaint)
        c3.drawText("- Середнє навантаження мережі: ${"%.1f".format(avgLoad)} МВт", 40f, 125f, textPaint)
        c3.drawText("- Пікове навантаження: $peakLoad МВт", 40f, 150f, textPaint)
        c3.drawText("- Максимальна зафіксована температура проводу: $maxTempFound °C", 40f, 175f, textPaint)
        c3.drawText("Рекомендація: у години пікового навантаження перерозподіляти транзит", 40f, 220f, textPaint)
        c3.drawText("через резервні лінії 330 кВ для зменшення теплових втрат.", 40f, 240f, textPaint)
        c3.drawText("Сторінка 3 / 3", 480f, 815f, textPaint)
        pdf.finishPage(page3)

        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        val outFile = File(dir, "PowerNetwork_Report.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        outFile.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    } finally {
        pdf.close()
    }
}