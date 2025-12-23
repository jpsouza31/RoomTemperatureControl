package com.app.arduinotemperature.ui.availableDevices

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class AvailableDevicesViewModel : ViewModel() {
    private val _devices = mutableStateListOf<BluetoothDevice>()
    val devices: List<BluetoothDevice> = _devices

    private var connectedSocket: BluetoothSocket? = null
    private val _deviceStatus = mutableStateMapOf<String, String>()

    private val _isConnected = mutableStateOf(false)

    fun addDevice(device: BluetoothDevice) {
        if (_devices.none { it.address == device.address }) {
            _devices.add(device)
        }
    }

    fun clear() = _devices.clear()

    fun setConnectedSocket(socket: BluetoothSocket?) {
        connectedSocket?.close() // Close previous connection
        connectedSocket = socket
        _isConnected.value = socket != null
    }

    override fun onCleared() {
        super.onCleared()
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
}
