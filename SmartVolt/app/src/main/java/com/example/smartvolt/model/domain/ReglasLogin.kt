package com.example.smartvolt.model.domain

const val DOMINIO_PERMITIDO = "smartvolt.cl"
private val REGEX_CORREO =
    Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

/** Resultado de validar el formulario: mensajes de error y qué campos marcar. */
data class ResultadoLogin(
    val mensajes: List<String> = emptyList(),
    val correoInvalido: Boolean = false,
    val passInvalida: Boolean = false
) {
    val esValido: Boolean get() = mensajes.isEmpty()
}

/** Valida solo el formato (correo, dominio y reglas de contraseña). Las credenciales las verifica el repositorio. */
fun validarFormatoLogin(correo: String, pass: String): ResultadoLogin {
    val mensajes = mutableListOf<String>()
    var correoMal = false
    var passMal = false
    val correoLimpio = correo.trim()

    if (!REGEX_CORREO.matches(correoLimpio)) {
        mensajes += "El correo no tiene un formato válido (debe incluir @ y un punto)."
        correoMal = true
    } else if (correoLimpio.substringAfter("@").lowercase() != DOMINIO_PERMITIDO) {
        mensajes += "El correo debe pertenecer al dominio @$DOMINIO_PERMITIDO."
        correoMal = true
    }

    if (pass.length <= 8) {
        mensajes += "La contraseña debe tener más de 8 caracteres."
        passMal = true
    }
    if (pass.none { it.isUpperCase() }) {
        mensajes += "La contraseña debe incluir al menos una letra mayúscula."
        passMal = true
    }
    if (pass.none { !it.isLetterOrDigit() }) {
        mensajes += "La contraseña debe incluir al menos un símbolo (por ejemplo #, @ o !)."
        passMal = true
    }
    return ResultadoLogin(mensajes, correoMal, passMal)
}