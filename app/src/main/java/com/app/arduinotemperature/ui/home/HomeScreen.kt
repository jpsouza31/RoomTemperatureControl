package com.app.arduinotemperature.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.arduinotemperature.ui.composables.AutomaticControlSection
import com.app.arduinotemperature.ui.composables.AvailableDevicesSheet
import com.app.arduinotemperature.ui.composables.ConnectionStatus
import com.app.arduinotemperature.ui.composables.ControlMode
import com.app.arduinotemperature.ui.composables.ManualControlSection
import com.app.arduinotemperature.ui.composables.PermissionSection
import com.app.arduinotemperature.ui.composables.TemperatureDisplay
import com.app.arduinotemperature.ui.theme.ArduinoTemperatureTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    var permissionsGranted by remember { mutableStateOf(false) }
    var isAutoMode by remember { mutableStateOf(false) }
    var targetTemperature by remember { mutableStateOf("24") }
    var showDevicesSheet by remember { mutableStateOf(false) }

    val currentTemperature = viewModel.currentTemperature
    val isConnected = viewModel.isConnected()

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

                    if (showDevicesSheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showDevicesSheet = false },
                            sheetState = rememberModalBottomSheetState(
                                skipPartiallyExpanded = true
                            )
                        ) {
                            AvailableDevicesSheet(
                                addDevice = { device -> viewModel.addDevice(device) },
                                isConnected = viewModel.isConnected(),
                                devices = viewModel.devices,
                                setDeviceStatus = { deviceAddress, status ->
                                    viewModel.setDeviceStatus(deviceAddress, status)
                                },
                                connectToDevice = { device, onResult ->
                                    viewModel.connectToDevice(device, onResult)
                                },
                                setConnectedSocket = { socket ->
                                    viewModel.setConnectedSocket(socket)
                                },
                                getDeviceStatus = { deviceAddress ->
                                    viewModel.getDeviceStatus(deviceAddress) ?: ""
                                },
                                getConnectionStatus = { bluetoothAdapter, device ->
                                    viewModel.getConnectionStatus(bluetoothAdapter, device)
                                },
                                onDismiss = { showDevicesSheet = false }
                            )
                        }
                    }

                    ConnectionStatus(
                        isConnected = isConnected,
                        onConnectPressed = { showDevicesSheet = true }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    TemperatureDisplay(currentTemperature = currentTemperature)

                    Spacer(modifier = Modifier.height(24.dp))

                    ControlMode(
                        isAutoMode = isAutoMode,
                        onModeChanged = {
                            isAutoMode = it
                            if (it) {
                                viewModel.sendData(viewModel.getConnectedSocket(), "2")
                            } else {
                                viewModel.sendData(viewModel.getConnectedSocket(), "3")
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (!isAutoMode) {
                        ManualControlSection(
                            onSendCommand = { command ->
                                viewModel.sendData(viewModel.getConnectedSocket(), command)
                            }
                        )
                    } else {
                        AutomaticControlSection(
                            targetTemperature = targetTemperature,
                            onTargetTemperatureChanged = { targetTemperature = it },
                            onSendCommand = { command ->
                                viewModel.sendData(viewModel.getConnectedSocket(), command)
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