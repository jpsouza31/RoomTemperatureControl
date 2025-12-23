package com.app.arduinotemperature.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.arduinotemperature.ui.theme.ArduinoTemperatureTheme

@Composable
fun ManualControlSection(
    modifier: Modifier = Modifier,
    onSendCommand: (String) -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Controle Manual",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionButton(
                    modifier = Modifier.weight(1f),
                    onPressed = {
                        onSendCommand("1")
                    },
                    containerColor = Color(0xFF4CAF50),
                    icon = Icons.Default.PlayArrow,
                    text = "LIGAR"
                )

                ActionButton(
                    modifier = Modifier.weight(1f),
                    onPressed = {
                        onSendCommand("0")
                    },
                    containerColor = Color(0xFFF44336),
                    icon = Icons.Default.Close,
                    text = "DESLIGAR"
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ManualControlSectionPreview(modifier: Modifier = Modifier) {
    ArduinoTemperatureTheme {
        ManualControlSection()
    }
}