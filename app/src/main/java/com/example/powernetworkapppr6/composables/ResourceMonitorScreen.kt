package com.example.powernetworkapppr6.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.powernetworkapppr6.data.DeviceResourceUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun ResourceMonitorScreen(
    isDarkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    val context = LocalContext.current

    var cpuUsage by remember { mutableStateOf(0) }
    var memoryUsage by remember { mutableStateOf(0) }
    var batteryLevel by remember { mutableStateOf(100) }
    var networkActivity by remember { mutableStateOf(0) }

    val memoryHistory = remember { mutableStateListOf<Float>() }
    val networkHistory = remember { mutableStateListOf<Float>() }

    LaunchedEffect(Unit) {
        while (true) {
            val (cpu, mem, bat, net) = withContext(Dispatchers.IO) {
                listOf(
                    DeviceResourceUtil.getCpuUsagePercent(),
                    DeviceResourceUtil.getMemoryUsagePercent(context),
                    DeviceResourceUtil.getBatteryLevelPercent(context),
                    DeviceResourceUtil.getNetworkActivityPercent()
                )
            }
            cpuUsage = cpu
            memoryUsage = mem
            batteryLevel = bat
            networkActivity = net

            memoryHistory.add(mem.toFloat())
            networkHistory.add(net.toFloat())
            if (memoryHistory.size > 25) memoryHistory.removeAt(0)
            if (networkHistory.size > 25) networkHistory.removeAt(0)

            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ресурси пристрою (Заняття 26)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (isDarkTheme) "Темна" else "Світла", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.width(6.dp))
                Switch(checked = isDarkTheme, onCheckedChange = onToggleTheme)
            }
        }

        AnimatedResourceProgress("CPU", cpuUsage)
        AnimatedResourceProgress("Оперативна пам'ять (RAM)", memoryUsage)
        AnimatedResourceProgress("Заряд батареї", batteryLevel, invertColor = false)
        AnimatedResourceProgress("Мережева активність", networkActivity)

        Button(
            onClick = {
                memoryHistory.clear()
                networkHistory.clear()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Очистити історію графіків")
        }

        Text("Історія RAM (синій) та Мережі (зелений):", style = MaterialTheme.typography.bodySmall)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                drawHistoryPath(memoryHistory, Color(0xFF1976D2))
                drawHistoryPath(networkHistory, Color(0xFF388E3C))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHistoryPath(
    values: List<Float>,
    color: Color
) {
    if (values.size < 2) return
    val stepX = size.width / (values.size - 1).coerceAtLeast(1)
    val path = Path()
    values.forEachIndexed { index, v ->
        val x = index * stepX
        val y = size.height - ((v / 100f).coerceIn(0f, 1f) * size.height)
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path = path, color = color, style = Stroke(width = 4f))
}

@Composable
private fun AnimatedResourceProgress(
    label: String,
    percent: Int,
    invertColor: Boolean = true
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (percent / 100f).coerceIn(0f, 1f),
        label = "resProgress"
    )
    val targetColor = if (invertColor) {
        when {
            percent > 80 -> Color(0xFFD32F2F)
            percent > 50 -> Color(0xFFFBC02D)
            else -> Color(0xFF388E3C)
        }
    } else {
        when {
            percent < 20 -> Color(0xFFD32F2F)
            percent < 50 -> Color(0xFFFBC02D)
            else -> Color(0xFF388E3C)
        }
    }
    val animatedColor by animateColorAsState(targetValue = targetColor, label = "resColor")

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("$label: $percent%", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(4.dp))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .background(Color.Gray.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
        ) {
            Box(
                modifier = Modifier
                    .width(maxWidth * animatedProgress)
                    .fillMaxHeight()
                    .background(animatedColor, RoundedCornerShape(8.dp))
            )
        }
    }
}