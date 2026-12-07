package com.example.smartvolt.model.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.smartvolt.model.domain.RolUsuario
import com.example.smartvolt.model.domain.SesionUsuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.longPreferencesKey

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smartvolt_prefs")

class PreferenciasSesion(private val context: Context) {

    private companion object {
        val SESION_ACTIVA = booleanPreferencesKey("sesion_activa")
        val CORREO = stringPreferencesKey("correo")
        val NOMBRE = stringPreferencesKey("nombre")
        val ROL = stringPreferencesKey("rol")
        val TRABAJADOR_ID = longPreferencesKey("trabajador_id")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val TOKEN_TYPE = stringPreferencesKey("token_type")
        val FAENA_ID = longPreferencesKey("faena_id")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }

    val sesionActiva: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[SESION_ACTIVA] ?: false }

    val correo: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[CORREO] ?: "" }

    /** Sesión guardada, o null si no hay sesión o el rol guardado no se reconoce. */
    val sesion: Flow<SesionUsuario?> = context.dataStore.data.map { prefs ->
        if (prefs[SESION_ACTIVA] != true) return@map null
        val accessToken = prefs[ACCESS_TOKEN] ?: return@map null
        val rol = prefs[ROL]
            ?.let { runCatching { RolUsuario.valueOf(it) }.getOrNull() }
            ?: return@map null
        // Una sesión guardada antes de este cambio no tiene ID: obliga a iniciar sesión de nuevo
        val trabajadorId = prefs[TRABAJADOR_ID] ?: return@map null
        val refreshToken = prefs[REFRESH_TOKEN] ?: return@map null
        SesionUsuario(
            correo = prefs[CORREO].orEmpty(),
            nombre = prefs[NOMBRE].orEmpty(),
            rol = rol,
            trabajadorId = trabajadorId,
            accessToken = accessToken,
            tokenType = prefs[TOKEN_TYPE] ?: "Bearer",
            faenaId = prefs[FAENA_ID],
            refreshToken = refreshToken
        )
    }

    suspend fun guardarSesion(sesion: SesionUsuario) {
        context.dataStore.edit { prefs ->
            prefs[SESION_ACTIVA] = true
            prefs[CORREO] = sesion.correo
            prefs[NOMBRE] = sesion.nombre
            prefs[ROL] = sesion.rol.name
            prefs[TRABAJADOR_ID] = sesion.trabajadorId
            sesion.accessToken?.let { prefs[ACCESS_TOKEN] = it } ?: prefs.remove(ACCESS_TOKEN)
            sesion.refreshToken?.let { prefs[REFRESH_TOKEN] = it } ?: prefs.remove(REFRESH_TOKEN)
            prefs[TOKEN_TYPE] = sesion.tokenType
            sesion.faenaId?.let { prefs[FAENA_ID] = it } ?: prefs.remove(FAENA_ID)
        }
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { it.clear() }
    }
}