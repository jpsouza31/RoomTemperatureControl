package com.app.arduinotemperature.ui.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.arduinotemperature.ui.theme.ArduinoTemperatureTheme

@Composable
fun ActionButton(
    modifier: Modifier = Modifier,
    onPressed: () -> Unit,
    containerColor: Color,
    icon: ImageVector = Icons.Default.Build,
    text: String = "Manual"
) {
    Button(
        onClick = onPressed,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text, fontSize = 16.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ActionButtonPreview(modifier: Modifier = Modifier) {
    ArduinoTemperatureTheme {
        ActionButton(
            onPressed = {},
            containerColor = Color(0xFF2196F3)
        )
    }
}