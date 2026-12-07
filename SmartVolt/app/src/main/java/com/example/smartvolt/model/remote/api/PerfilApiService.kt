package com.example.smartvolt.model.remote.api

import com.example.smartvolt.model.remote.dto.PerfilPropioResponse
import retrofit2.Response
import retrofit2.http.GET

interface PerfilApiService {
    @GET("api/v1/perfil/mio")
    suspend fun obtenerPropio(): Response<PerfilPropioResponse>
}
