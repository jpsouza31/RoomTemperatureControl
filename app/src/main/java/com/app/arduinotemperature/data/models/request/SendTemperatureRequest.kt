package com.app.arduinotemperature.data.models.request

data class SendTemperatureRequest(
    val temp: String,
    val date: String
)
