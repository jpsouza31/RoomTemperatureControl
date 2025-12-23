package com.app.arduinotemperature.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AutomaticControlSection(
    modifier: Modifier = Modifier,
    targetTemperature: String,
    onTargetTemperatureChanged: (String) -> Unit,
    onSendCommand: (String) -> Unit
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
                text = "Controle Automático",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Temperature Input
            OutlinedTextField(
                value = targetTemperature,
                onValueChange = { onTargetTemperatureChanged(it) },
                label = { Text("Temperatura Alvo (°C)") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                ActionButton(
                    modifier = Modifier.weight(1f),
                    onPressed = {
                        onSendCommand("2")
                        onSendCommand(targetTemperature)
                    },
                    containerColor = Color(0xFF4CAF50),
                    icon = Icons.Default.PlayArrow,
                    text = "LIGAR AUTO"
                )

                ActionButton(
                    modifier = Modifier.weight(1f),
                    onPressed = {
                        onSendCommand("3")
                        onSendCommand(targetTemperature)
                    },
                    containerColor = Color(0xFFF44336),
                    icon = Icons.Default.Close,
                    text = "DESLIGAR AUTO"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "O sistema ligará/desligará automaticamente quando atingir a temperatura alvo",
                fontSize = 12.sp,
                color = Color(0xFF666666),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AutomaticControlSectionPreview(modifier: Modifier = Modifier) {

}