package com.example.smartvolt.model.repository.auth.remote

import com.example.smartvolt.model.domain.RolUsuario
import com.example.smartvolt.model.domain.SesionUsuario
import com.example.smartvolt.model.remote.LoginRequestApi
import com.example.smartvolt.model.remote.RetrofitAdmin
import com.example.smartvolt.model.repository.auth.AuthRepository
import com.example.smartvolt.model.repository.auth.CredencialesInvalidasException
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import retrofit2.HttpException
import java.io.IOException

class RemoteAuthRepository : AuthRepository {
    override suspend fun iniciarSesion(correo: String, password: String): SesionUsuario {
        val respuesta = try {
            RetrofitAdmin.authApi.iniciarSesion(LoginRequestApi(correo.trim(), password))
        } catch (e: HttpException) {
            if (e.code() == 401) throw CredencialesInvalidasException()
            throw ErrorDeDatosException(mensajeError(e), e)
        } catch (e: IOException) {
            throw ErrorDeDatosException("No se pudo conectar con el servidor. Revisa la conexión.", e)
        }

        val rol = runCatching { RolUsuario.valueOf(respuesta.rol) }.getOrElse {
            throw ErrorDeDatosException("El servidor devolvió un rol no reconocido.", it)
        }
        return SesionUsuario(
            correo = respuesta.correo,
            nombre = respuesta.nombre,
            rol = rol,
            trabajadorId = respuesta.trabajadorId,
            accessToken = respuesta.accessToken,
            tokenType = respuesta.tokenType,
            faenaId = respuesta.faenaId
        )
    }

    private fun mensajeError(error: HttpException): String {
        val cuerpo = error.response()?.errorBody()?.string().orEmpty()
        val mensaje = Regex("\"mensaje\"\\s*:\\s*\"([^\"]+)\"")
            .find(cuerpo)?.groupValues?.getOrNull(1)
        return mensaje ?: "No se pudo iniciar sesión (HTTP ${error.code()})."
    }
}
