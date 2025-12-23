package com.app.arduinotemperature

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.app.arduinotemperature.ui.ArduinoTemperature
import com.app.arduinotemperature.ui.theme.ArduinoTemperatureTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArduinoTemperatureTheme {
                ArduinoTemperature()
            }
        }
    }
}