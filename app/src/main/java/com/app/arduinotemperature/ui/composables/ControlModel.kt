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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.arduinotemperature.ui.theme.ArduinoTemperatureTheme

@Composable
fun ControlMode(
    modifier: Modifier = Modifier,
    isAutoMode: Boolean,
    onModeChanged: (Boolean) -> Unit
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
                text = "Modo de Controle",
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
                        onModeChanged(false)
                    },
                    containerColor = if (!isAutoMode) Color(0xFF2196F3) else Color(0xFFE0E0E0),
                    icon = Icons.Default.Build,
                    text = "Manual"
                )

                ActionButton(
                    modifier = Modifier.weight(1f),
                    onPressed = {
                        onModeChanged(true)
                    },
                    containerColor = if (isAutoMode) Color(0xFF4CAF50) else Color(0xFFE0E0E0),
                    icon = Icons.Default.Settings,
                    text = "Automático"
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ControlModelPreview(modifier: Modifier = Modifier) {
    ArduinoTemperatureTheme {
        ControlMode(
            isAutoMode = true,
            onModeChanged = {}
        )
    }
}