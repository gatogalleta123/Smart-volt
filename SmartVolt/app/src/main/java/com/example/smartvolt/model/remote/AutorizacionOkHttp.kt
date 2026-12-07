package com.example.smartvolt.model.remote

import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * Único punto donde se adjunta el JWT. No agrega token a rutas públicas ni pisa un
 * Authorization explícito (el logout lo envía a mano porque la sesión local ya se borró).
 */
class AutorizacionInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        if (original.header(ENCABEZADO) != null || esRutaPublica(original.url().encodedPath())) {
            return chain.proceed(original)
        }

        val sesion = SesionAutenticada.actual ?: return chain.proceed(original)
        val token = sesion.accessToken?.trim()?.takeIf(String::isNotEmpty)
            ?: return chain.proceed(original)

        val solicitud = original.newBuilder()
            .header(ENCABEZADO, "${sesion.tokenType.trim().ifBlank { "Bearer" }} $token")
            .build()
        return chain.proceed(solicitud)
    }

    private fun esRutaPublica(ruta: String): Boolean =
        ruta == "/" ||
                ruta.endsWith("/api/v1/auth/login") ||
                ruta.endsWith("/api/v1/auth/refresh") ||
                ruta.contains("/actuator/")

    companion object {
        const val ENCABEZADO = "Authorization"
    }
}

/**
 * Ante un 401 intenta renovar la sesión UNA vez y repite la solicitud con el token nuevo.
 * Si no hay token adjunto (login, health) no hace nada.
 */
class RenovadorTokenAuthenticator : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val solicitud = response.request()
        val encabezado = solicitud.header(AutorizacionInterceptor.ENCABEZADO) ?: return null

        // Ya se reintentó una vez con un token renovado y sigue fallando: no insistir
        if (intentos(response) > 1) return null

        val tokenFallido = encabezado.substringAfter(' ').trim()
        val nueva = GestorSesion.renovar(tokenFallido) ?: return null
        val token = nueva.accessToken ?: return null

        return solicitud.newBuilder()
            .header(
                AutorizacionInterceptor.ENCABEZADO,
                "${nueva.tokenType.trim().ifBlank { "Bearer" }} $token"
            )
            .build()
    }

    private fun intentos(response: Response): Int {
        var total = 1
        var previa = response.priorResponse()
        while (previa != null) {
            total++
            previa = previa.priorResponse()
        }
        return total
    }
}