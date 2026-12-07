package com.example.powernetworkapppr6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.powernetworkapppr6.composables.AnimationScreen
import com.example.powernetworkapppr6.composables.CalculatorScreen
import com.example.powernetworkapppr6.composables.DisplayModeSelector
import com.example.powernetworkapppr6.composables.FilesScreen
import com.example.powernetworkapppr6.composables.MediaScreen
import com.example.powernetworkapppr6.composables.PdfReportScreen
import com.example.powernetworkapppr6.composables.ResourceMonitorScreen
import com.example.powernetworkapppr6.ui.theme.PowerNetworkAppPr6Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Стан теми керується з екрану моніторингу ресурсів (Заняття 26)
            var isDarkTheme by remember { mutableStateOf(false) }
            var displayFor by remember { mutableStateOf(DisplayFor.ANIMATION_21) }

            PowerNetworkAppPr6Theme(darkTheme = isDarkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column {
                        DisplayModeSelector(
                            selected = displayFor,
                            onSelectedChange = { displayFor = it }
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        when (displayFor) {
                            DisplayFor.ANIMATION_21 -> AnimationScreen()
                            DisplayFor.FILES_22 -> FilesScreen()
                            DisplayFor.MEDIA_23 -> MediaScreen()
                            DisplayFor.PDF_24 -> PdfReportScreen()
                            DisplayFor.TEST_CALC_25 -> CalculatorScreen()
                            DisplayFor.MONITOR_26 -> ResourceMonitorScreen(
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = { isDarkTheme = it }
                            )
                        }
                    }
                }
            }
        }
    }
}