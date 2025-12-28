package com.app.arduinotemperature.network.internet

import com.app.arduinotemperature.data.models.request.SendTemperatureRequest
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

// Usei ngrok para conectar localmente
private const val BASE_URL =
    "https://3ee29362def4.ngrok-free.app/"

interface APIService {
    @POST("temperature")
    suspend fun sendTemperatureRequest(@Body sendTemperatureRequest: SendTemperatureRequest): Response<Unit>
}

object ServiceApi {
    val retrofitService : APIService by lazy {
        val logging: HttpLoggingInterceptor = HttpLoggingInterceptor()

        logging.setLevel(HttpLoggingInterceptor.Level.BODY)
        val httpClient = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(httpClient)
            .build()
        retrofit.create(APIService::class.java)
    }
}