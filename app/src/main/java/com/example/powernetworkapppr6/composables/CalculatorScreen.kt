package com.example.powernetworkapppr6.composables

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.powernetworkapppr6.data.NetworkCalculator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    calculator: NetworkCalculator = NetworkCalculator(),
    simulateDelayMs: Long = 300L
) {
    var currentInput by remember { mutableStateOf("") }
    var resistanceInput by remember { mutableStateOf("") }
    var inputPowerInput by remember { mutableStateOf("") }

    var resultText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Калькулятор ЛЕП для тестування (Заняття 25)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = currentInput,
            onValueChange = { currentInput = it },
            label = { Text("Струм у лінії (А)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_current")
        )

        OutlinedTextField(
            value = resistanceInput,
            onValueChange = { resistanceInput = it },
            label = { Text("Опір лінії (Ом)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_resistance")
        )

        OutlinedTextField(
            value = inputPowerInput,
            onValueChange = { inputPowerInput = it },
            label = { Text("Вхідна потужність (МВт)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_power")
        )

        Button(
            onClick = {
                val iVal = currentInput.toDoubleOrNull()
                val rVal = resistanceInput.toDoubleOrNull()
                val pVal = inputPowerInput.toDoubleOrNull()

                if (iVal == null || rVal == null || pVal == null) {
                    resultText = "Заповніть усі поля коректними числами"
                    return@Button
                }

                scope.launch {
                    isLoading = true
                    if (simulateDelayMs > 0L) delay(simulateDelayMs)
                    val losses = calculator.calculateLossesMw(iVal, rVal)
                    val eff = calculator.calculateEfficiencyPercent(pVal, losses)
                    resultText = "Втрати: $losses МВт | ККД: $eff%"
                    isLoading = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("calc_button")
        ) {
            Text("Розрахувати параметри ЛЕП")
        }

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.testTag("loading_indicator"))
        }

        if (resultText.isNotBlank()) {
            Text(
                text = resultText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.testTag("result_text")
            )
        }
    }
}