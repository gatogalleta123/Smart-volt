package com.example.smartvolt.model.remote

import com.example.smartvolt.model.remote.api.AsistenciaApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // 10.0.2.2 es el alias para la máquina host desde el emulador de Android
    private const val BASE_URL = "https://smart-volt-api.onrender.com/"

    val asistenciaApi: AsistenciaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AsistenciaApiService::class.java)
    }
}
