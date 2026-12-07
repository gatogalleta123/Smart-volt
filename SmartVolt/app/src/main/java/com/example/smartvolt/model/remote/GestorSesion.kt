package com.example.smartvolt.model.remote

import com.example.smartvolt.model.domain.SesionUsuario
import com.example.smartvolt.model.local.preferences.PreferenciasSesion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Ciclo de vida de la sesión: renovación del access token, expiración y cierre.
 * Se inicializa una vez en SmartVoltApp.
 */
object GestorSesion {

    private val cerrojo = Any()

    @Volatile
    private var preferencias: PreferenciasSesion? = null

    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _sesionExpirada = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** Emite cuando el servidor rechazó el refresh token y hay que volver al Login. */
    val sesionExpirada: SharedFlow<Unit> = _sesionExpirada.asSharedFlow()

    fun inicializar(preferencias: PreferenciasSesion) {
        this.preferencias = preferencias
    }

    /**
     * Canjea el refresh token por un par nuevo. Bloqueante: la llama el Authenticator en un
     * hilo de OkHttp. Devuelve la sesión vigente o null si no se pudo renovar.
     * Solo un fallo de red o 5xx deja la sesión intacta; un 401/403 la cierra.
     */
    fun renovar(accessTokenFallido: String): SesionUsuario? = synchronized(cerrojo) {
        val actual = SesionAutenticada.actual ?: return null

        // Otra solicitud ya renovó mientras esta esperaba el cerrojo: reutilizar el token nuevo.
        // Reusar el refresh token anterior haría que el backend revoque toda la sesión.
        if (actual.accessToken != accessTokenFallido) return actual

        val refresh = actual.refreshToken
        if (refresh == null) {
            expirar()
            return null
        }

        try {
            val respuesta = RetrofitClient.authApiSinSesion
                .renovarSesion(RefreshTokenRequestApi(refresh))
                .execute()

            when {
                respuesta.isSuccessful -> {
                    val nueva = respuesta.body()?.aSesion() ?: return null
                    SesionAutenticada.actual = nueva
                    persistir(nueva)
                    nueva
                }
                respuesta.code() == 401 || respuesta.code() == 403 -> {
                    expirar()
                    null
                }
                else -> null // 429 o 5xx: se puede reintentar más tarde
            }
        } catch (e: Exception) {
            // Sin red o respuesta ilegible: no se cierra la sesión por un fallo transitorio
            null
        }
    }

    /**
     * Cierra la sesión local de inmediato y revoca el refresh token en el servidor
     * en segundo plano (si no hay red, el token vence solo a los 7 días).
     */
    suspend fun cerrarSesion() {
        val sesion = synchronized(cerrojo) {
            SesionAutenticada.actual.also { SesionAutenticada.actual = null }
        }
        preferencias?.cerrarSesion()
        sesion?.let(::revocarEnServidor)
    }

    private fun revocarEnServidor(sesion: SesionUsuario) {
        val refresh = sesion.refreshToken ?: return
        val autorizacion = sesion.accessToken?.let { "${sesion.tokenType.ifBlank { "Bearer" }} $it" }
        alcance.launch {
            try {
                RetrofitClient.authApiSinSesion.cerrarSesion(autorizacion, RefreshTokenRequestApi(refresh))
            } catch (_: Exception) {
                // Mejor esfuerzo: la sesión local ya está cerrada
            }
        }
    }

    private fun expirar() {
        SesionAutenticada.actual = null
        runBlocking { preferencias?.cerrarSesion() }
        _sesionExpirada.tryEmit(Unit)
    }

    private fun persistir(sesion: SesionUsuario) {
        runBlocking { preferencias?.guardarSesion(sesion) }
    }
}