package com.example.smartvolt.model.remote

/**
 * Mantiene compatibilidad con componentes que utilicen RetrofitAdmin delegando en RetrofitClient.
 */
object RetrofitAdmin {
    val URL_API: String get() = RetrofitClient.URL_BASE
    val authApi: AuthApi get() = RetrofitClient.authApi
    val adminApi: AdminApi get() = RetrofitClient.adminApi
}