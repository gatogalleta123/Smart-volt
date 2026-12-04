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

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smartvolt_prefs")

class PreferenciasSesion(private val context: Context) {

    private companion object {
        val SESION_ACTIVA = booleanPreferencesKey("sesion_activa")
        val CORREO = stringPreferencesKey("correo")
        val NOMBRE = stringPreferencesKey("nombre")
        val ROL = stringPreferencesKey("rol")
    }

    val sesionActiva: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[SESION_ACTIVA] ?: false }

    val correo: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[CORREO] ?: "" }

    /** Sesión guardada, o null si no hay sesión o el rol guardado no se reconoce. */
    val sesion: Flow<SesionUsuario?> = context.dataStore.data.map { prefs ->
        if (prefs[SESION_ACTIVA] != true) return@map null
        val rol = prefs[ROL]
            ?.let { runCatching { RolUsuario.valueOf(it) }.getOrNull() }
            ?: return@map null
        SesionUsuario(
            correo = prefs[CORREO].orEmpty(),
            nombre = prefs[NOMBRE].orEmpty(),
            rol = rol
        )
    }

    suspend fun guardarSesion(sesion: SesionUsuario) {
        context.dataStore.edit { prefs ->
            prefs[SESION_ACTIVA] = true
            prefs[CORREO] = sesion.correo
            prefs[NOMBRE] = sesion.nombre
            prefs[ROL] = sesion.rol.name
        }
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { it.clear() }
    }
}