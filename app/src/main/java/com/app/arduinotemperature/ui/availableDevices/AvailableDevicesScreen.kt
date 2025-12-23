package com.app.arduinotemperature.ui.availableDevices

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.IntentFilter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

// Standard Serial Port Profile UUID for Arduino
private val MY_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

@Composable
fun AvailableDevicesScreen(
    viewModel: AvailableDevicesViewModel = viewModel()
) {
    val context = LocalContext.current
    val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

    val receiver = remember {
        BluetoothReceiver { device ->
            viewModel.addDevice(device)
        }
    }

    DisposableEffect(Unit) {
        val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
        context.registerReceiver(receiver, filter)

        bluetoothAdapter?.startDiscovery()

        onDispose {
            bluetoothAdapter?.cancelDiscovery()
            context.unregisterReceiver(receiver)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Control buttons - show when connected
        if (true || viewModel.isConnected()) {
            Text(
                text = "Device Connected - ${viewModel.isConnected()} - Send Commands:",
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        sendData(viewModel.getConnectedSocket(), "1")
                    }
                ) {
                    Text("Send 1")
                }

                Button(
                    onClick = {
                        sendData(viewModel.getConnectedSocket(), "2")
                    }
                ) {
                    Text("Send 2")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Device list
        Text(
            text = "Léo queima rosca:",
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn {
            items(
                items = viewModel.devices,
                key = { it.address }
            ) { device ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DeviceItem(
                        device = device,
                        onClick = {
                            bluetoothAdapter?.cancelDiscovery()

                            // Set status to connecting
                            viewModel.setDeviceStatus(device.address, "Connecting...")

                            // Connect to device
                            connectToDevice(device) { socket, success ->
                                // Run on Main thread to trigger recomposition
                                CoroutineScope(Dispatchers.Main).launch {
                                    if (success) {
                                        // Connection successful
                                        viewModel.setConnectedSocket(socket)
                                        viewModel.setDeviceStatus(device.address, "Connected")
                                    } else {
                                        // Connection failed
                                        viewModel.setDeviceStatus(device.address, "Failed")
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "OPA: ${viewModel.getDeviceStatus(device.address) ?: getConnectionStatus(bluetoothAdapter, device)}",
                        modifier = Modifier.padding(start = 8.dp, end = 16.dp)
                    )
                }
            }
        }
    }
}

fun sendData(socket: BluetoothSocket?, data: String) {
    if (socket == null) {
        println("Socket is null, cannot send data")
        return
    }

    CoroutineScope(Dispatchers.IO).launch {
        try {
            val outputStream: OutputStream = socket.outputStream
            outputStream.write(data.toByteArray())
            outputStream.flush()
            println("Data sent: $data")
        } catch (e: IOException) {
            e.printStackTrace()
            println("Failed to send data: ${e.message}")
        }
    }
}

fun connectToDevice(
    device: BluetoothDevice,
    onResult: (BluetoothSocket?, Boolean) -> Unit
) {
    CoroutineScope(Dispatchers.IO).launch {
        var socket: BluetoothSocket? = null
        try {
            // Create RFCOMM socket
            socket = device.createRfcommSocketToServiceRecord(MY_UUID)

            // Connect (this blocks until connection is made or fails)
            socket.connect()

            // Success
            onResult(socket, true)
        } catch (e: IOException) {
            // Connection failed
            e.printStackTrace()
            try {
                socket?.close()
            } catch (closeException: IOException) {
                closeException.printStackTrace()
            }
            onResult(null, false)
        }
    }
}

fun getConnectionStatus(bluetoothAdapter: BluetoothAdapter?, device: BluetoothDevice): String {
    if (bluetoothAdapter == null) return "Unknown"

    val bondState = when (device.bondState) {
        BluetoothDevice.BOND_BONDED -> "Paired"
        BluetoothDevice.BOND_BONDING -> "Pairing..."
        BluetoothDevice.BOND_NONE -> "Not Paired"
        else -> "Unknown"
    }

    try {
        val method = device.javaClass.getMethod("isConnected")
        val isConnected = method.invoke(device) as Boolean
        return if (isConnected) "Connected" else bondState
    } catch (e: Exception) {
        return bondState
    }
}

@Composable
fun DeviceItem(
    device: BluetoothDevice,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text(
        text = "${device.name ?: "Unknown"}\n${device.address}",
        modifier = modifier
            .padding(16.dp)
            .clickable { onClick() }
    )
}