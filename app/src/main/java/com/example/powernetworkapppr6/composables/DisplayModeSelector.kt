package com.example.powernetworkapppr6.composables

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.powernetworkapppr6.DisplayFor

@Composable
fun DisplayModeSelector(
    selected: DisplayFor,
    onSelectedChange: (DisplayFor) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 34.dp, start = 12.dp, end = 12.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Практична 6: Мережа передачі електроенергії",
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DisplayFor.values().forEach { mode ->
                Button(
                    onClick = { onSelectedChange(mode) },
                    enabled = mode != selected,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = when (mode) {
                            DisplayFor.ANIMATION_21 -> "21: Анімація"
                            DisplayFor.FILES_22 -> "22: CSV/JSON"
                            DisplayFor.MEDIA_23 -> "23: Фото/Док"
                            DisplayFor.PDF_24 -> "24: PDF"
                            DisplayFor.TEST_CALC_25 -> "25: Тести"
                            DisplayFor.MONITOR_26 -> "26: Ресурси"
                        }
                    )
                }
            }
        }
    }
}