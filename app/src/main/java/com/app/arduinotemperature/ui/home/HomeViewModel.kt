package com.app.arduinotemperature.ui.home

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.arduinotemperature.data.models.request.SendTemperatureRequest
import com.app.arduinotemperature.network.internet.ServiceApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.time.Instant
import java.util.UUID

data class TemperatureData(
    val temperature: Float = 0f,
)

class HomeViewModel : ViewModel() {
    private val _devices = mutableStateListOf<BluetoothDevice>()
    val devices: List<BluetoothDevice> = _devices

    private var connectedSocket: BluetoothSocket? = null
    private val _deviceStatus = mutableStateMapOf<String, String>()

    private val _isConnected = mutableStateOf(false)

    private val _currentTemperature = mutableStateOf("--")
    val currentTemperature: String get() = _currentTemperature.value

    private var listeningJob: Job? = null

    private val MY_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    fun addDevice(device: BluetoothDevice) {
        if (_devices.none { it.address == device.address }) {
            _devices.add(device)
        }
    }

    fun clear() = _devices.clear()

    fun setConnectedSocket(socket: BluetoothSocket?) {
        connectedSocket?.close()
        connectedSocket = socket
        _isConnected.value = socket != null

        if (socket != null) {
            startListeningToData()
        } else {
            stopListeningToData()
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopListeningToData()
        connectedSocket?.close()
        _isConnected.value = false
    }

    fun setDeviceStatus(deviceAddress: String, status: String) {
        _deviceStatus[deviceAddress] = status
    }

    fun getDeviceStatus(deviceAddress: String): String? {
        return _deviceStatus[deviceAddress]
    }

    fun isConnected(): Boolean {
        return connectedSocket?.isConnected == true
    }

    fun getConnectedSocket(): BluetoothSocket? {
        return connectedSocket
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
                socket = device.createRfcommSocketToServiceRecord(MY_UUID)

                socket.connect()

                onResult(socket, true)
            } catch (e: IOException) {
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

    private fun startListeningToData() {
        listeningJob?.cancel()
        listeningJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                val inputStream: InputStream? = connectedSocket?.inputStream
                val buffer = ByteArray(1024)
                var stringBuilder = StringBuilder()

                while (connectedSocket?.isConnected == true) {
                    val bytes = inputStream?.read(buffer)
                    if (bytes != null && bytes > 0) {
                        val data = String(buffer, 0, bytes)
                        stringBuilder.append(data)

                        val lines = stringBuilder.toString().split("\n")

                        for (i in 0 until lines.size - 1) {
                            processReceivedData(lines[i].trim())
                        }

                        stringBuilder = StringBuilder(lines.last())
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
                println("Error reading from Bluetooth: ${e.message}")

                launch(Dispatchers.Main) {
                    _isConnected.value = false
                    _currentTemperature.value = "--"
                }
            }
        }
    }

    private fun stopListeningToData() {
        listeningJob?.cancel()
        listeningJob = null
    }

    private fun processReceivedData(data: String) {
        when {
            data.startsWith("T:") -> {
                parseTemperatureData(data)
            }

            data == "RELAY_ON_AUTO" -> {
                println("Relay turned ON automatically")
            }
            data == "RELAY_OFF_AUTO" -> {
                println("Relay turned OFF automatically")
            }
            data == "ERRO_SENSOR" -> {
                viewModelScope.launch(Dispatchers.Main) {
                    _currentTemperature.value = "ERRO"
                }
            }

            else -> {
                println("Unknown message: $data")
            }
        }
    }

    private fun parseTemperatureData(data: String) {
        try {
            val parts = data.split(",")
            val tempStr = parts.getOrNull(0)?.substringAfter("T:")?.trim()
            val temp = tempStr?.toFloatOrNull()

            viewModelScope.launch(Dispatchers.Main) {
                temp?.let {
                    _currentTemperature.value = String.format("%.1f", it)
                }
            }

            sendTemperatureToServer(temp.toString())

            println("Parsed - Temp: $temp°C")
        } catch (e: Exception) {
            e.printStackTrace()
            println("Error parsing temperature data: ${e.message}")
        }
    }

    fun sendTemperatureToServer(temperature: String) {
        viewModelScope.launch {
            val service = ServiceApi.retrofitService
            val sendTemperatureRequest = SendTemperatureRequest(
                temp = temperature,
                date = Instant.now().toString()
            )
            val response = service.sendTemperatureRequest(sendTemperatureRequest)
            if (response.isSuccessful) {
                println("Temperature sent successfully")
            } else {
                println("Temperature sent not successfully")
            }
        }
    }
}