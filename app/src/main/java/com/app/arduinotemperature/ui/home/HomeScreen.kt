package com.app.arduinotemperature.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.app.arduinotemperature.ui.composables.AutomaticControlSection
import com.app.arduinotemperature.ui.composables.ConnectionStatus
import com.app.arduinotemperature.ui.composables.ControlMode
import com.app.arduinotemperature.ui.composables.ManualControlSection
import com.app.arduinotemperature.ui.composables.PermissionSection
import com.app.arduinotemperature.ui.composables.TemperatureDisplay
import com.app.arduinotemperature.ui.theme.ArduinoTemperatureTheme

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onConnectPressed: () -> Unit = {},
    onSendCommand: (String) -> Unit = {}
) {
    var permissionsGranted by remember { mutableStateOf(false) }
    var isConnected by remember { mutableStateOf(false) }
    var isAutoMode by remember { mutableStateOf(false) }
    var targetTemperature by remember { mutableStateOf("24") }
    var currentTemperature by remember { mutableStateOf("--") }

    fun onPermissionGranted() {
        permissionsGranted = true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFFF5F5F5),
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!permissionsGranted) {
                    PermissionSection(
                        onPermissionsGranted = { onPermissionGranted() }
                    )
                } else {
                    ConnectionStatus(
                        isConnected = isConnected,
                        onConnectPressed = { onConnectPressed() }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    TemperatureDisplay(currentTemperature = currentTemperature)

                    Spacer(modifier = Modifier.height(24.dp))

                    ControlMode(
                        isAutoMode = isAutoMode,
                        onModeChanged = { isAutoMode = it }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (!isAutoMode) {
                        ManualControlSection(
                            onSendCommand = { command ->
                                onSendCommand(command)
                            }
                        )
                    } else {
                        AutomaticControlSection(
                            targetTemperature = targetTemperature,
                            onTargetTemperatureChanged = { targetTemperature = it },
                            onSendCommand = { command ->
                                onSendCommand(command)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ArduinoTemperatureTheme {
        HomeScreen()
    }
}