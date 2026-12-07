package com.example.powernetworkapppr6.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/**
 * Заняття №21: Інтерактивний анімований дашборд параметрів електромережі.
 */
@Composable
fun AnimationScreen() {
    var lineLoad by remember { mutableStateOf(55f) }      // Завантаження ЛЕП (%)
    var wireTemp by remember { mutableStateOf(42f) }      // Температура проводу (°C)
    var efficiency by remember { mutableStateOf(92f) }    // ККД передачі (%)

    // Автоматичний перерахунок ККД при зміні навантаження та температури
    LaunchedEffect(lineLoad, wireTemp) {
        val calculatedEff = (100f - lineLoad * 0.08f - wireTemp * 0.12f).coerceIn(50f, 99f)
        efficiency = calculatedEff
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Інтерактивний дашборд ЛЕП (Заняття 21)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        InteractiveMetricBar(
            label = "Завантаження ЛЕП (%)",
            value = lineLoad,
            maxValue = 100f,
            invertColors = true
        ) { newVal -> lineLoad = newVal }

        InteractiveMetricBar(
            label = "Температура проводу (°C)",
            value = wireTemp,
            maxValue = 100f,
            invertColors = true
        ) { newVal -> wireTemp = newVal }

        InteractiveMetricBar(
            label = "ККД передачі (%)",
            value = efficiency,
            maxValue = 100f,
            invertColors = false
        ) { newVal -> efficiency = newVal }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Регулювання завантаження ЛЕП вручну:",
            style = MaterialTheme.typography.bodySmall
        )
        Slider(
            value = lineLoad,
            onValueChange = { lineLoad = it },
            valueRange = 0f..100f
        )

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                lineLoad = Random.nextFloat() * 100f
                wireTemp = 15f + Random.nextFloat() * 75f
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Оновити показники телеметрії")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Підказка: натисніть на будь-яку шкалу, щоб збільшити значення на +10",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun InteractiveMetricBar(
    label: String,
    value: Float,
    maxValue: Float,
    invertColors: Boolean,
    onValueChange: (Float) -> Unit
) {
    val fraction = (value / maxValue).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 400),
        label = "barWidth"
    )

    val targetColor = if (invertColors) {
        when {
            fraction > 0.8f -> Color(0xFFD32F2F)
            fraction > 0.5f -> Color(0xFFFBC02D)
            else -> Color(0xFF388E3C)
        }
    } else {
        when {
            fraction > 0.8f -> Color(0xFF388E3C)
            fraction > 0.6f -> Color(0xFFFBC02D)
            else -> Color(0xFFD32F2F)
        }
    }

    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 400),
        label = "barColor"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable {
                val next = if (value + 10f > maxValue) 10f else value + 10f
                onValueChange(next)
            }
    ) {
        Text(text = "$label: ${value.toInt()}", fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(4.dp))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .background(Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
        ) {
            Box(
                modifier = Modifier
                    .width(maxWidth * animatedFraction)
                    .fillMaxHeight()
                    .background(animatedColor, RoundedCornerShape(10.dp))
            )
        }
    }
}