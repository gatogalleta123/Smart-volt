package com.example.smartvolt.model.domain

/** Errores por campo (null = campo correcto). La UI solo pinta; la lógica vive aquí. */
data class ErroresUsuario(
    val nombre: String? = null,
    val rut: String? = null,
    val correo: String? = null,
    val cargo: String? = null,
    val faena: String? = null,
    val rol: String? = null
) {
    val esValido: Boolean get() = listOf(nombre, rut, correo, cargo, faena, rol).all { it == null }
}

data class ErroresFaena(
    val nombre: String? = null,
    val direccion: String? = null,
    val supervisor: String? = null,
    val radio: String? = null,
    val latitud: String? = null,
    val longitud: String? = null
) {
    val esValido: Boolean get() = listOf(nombre, direccion, supervisor, radio, latitud, longitud).all { it == null }
}

data class ErroresAviso(
    val destinatario: String? = null,
    val titulo: String? = null,
    val mensaje: String? = null
) {
    val esValido: Boolean get() = listOf(destinatario, titulo, mensaje).all { it == null }
}

/**
 * Validaciones de los formularios del administrador.
 * Lógica pura de Kotlin (sin Android): fácil de probar con JUnit y de replicar en Spring Boot.
 */
object ValidacionesAdmin {

    private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")
    const val MIN_MOTIVO = 10
    const val RADIO_MIN = 10
    const val RADIO_MAX = 5000

    /** Valida RUT chileno con dígito verificador (módulo 11). Acepta puntos y guion. */
    fun rutEsValido(rut: String): Boolean {
        val limpio = rut.filter { it.isLetterOrDigit() }.uppercase()
        if (limpio.length !in 8..9) return false
        val cuerpo = limpio.dropLast(1)
        val dv = limpio.last()
        if (!cuerpo.all { it.isDigit() }) return false
        var suma = 0
        var multiplicador = 2
        for (c in cuerpo.reversed()) {
            suma += c.digitToInt() * multiplicador
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
        }
        val resto = 11 - (suma % 11)
        val esperado = when (resto) {
            11 -> '0'
            10 -> 'K'
            else -> resto.digitToChar()
        }
        return dv == esperado
    }

    fun validarNombre(nombre: String): String? {
        val partes = nombre.trim().split(Regex("\\s+")).filter { it.length >= 2 }
        val soloLetras = nombre.all { it.isLetter() || it == ' ' || it == '\'' || it == '-' }
        return when {
            nombre.isBlank() -> "El nombre es obligatorio."
            !soloLetras -> "El nombre solo puede contener letras."
            partes.size < 2 -> "Ingresa nombre y apellido."
            else -> null
        }
    }

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "El correo es obligatorio."
        !REGEX_CORREO.matches(correo.trim()) -> "Ingresa un correo válido (ej. nombre@example.com)."
        else -> null
    }

    fun validarRut(rut: String): String? = when {
        rut.isBlank() -> "El RUT es obligatorio."
        !rutEsValido(rut) -> "El RUT no es válido (revisa el dígito verificador)."
        else -> null
    }

    fun validarUsuario(f: FormularioUsuario, edicion: Boolean): ErroresUsuario = ErroresUsuario(
        nombre = validarNombre(f.nombre),
        // RUT y correo quedan bloqueados al editar: no se revalidan
        rut = if (edicion) null else validarRut(f.rut),
        correo = if (edicion) null else validarCorreo(f.correo),
        cargo = if (f.cargo.isBlank()) "Selecciona un cargo." else null,
        faena = if (f.faena.isBlank()) "Selecciona una faena." else null,
        rol = if (f.rol == null) "Selecciona un rol." else null
    )

    fun validarFaena(f: FormularioFaena): ErroresFaena {
        val radio = f.radio.trim().toIntOrNull()
        val latitud = f.latitud.trim().toDoubleOrNull()
        val longitud = f.longitud.trim().toDoubleOrNull()
        return ErroresFaena(
            nombre = when {
                f.nombre.isBlank() -> "El nombre es obligatorio."
                f.nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres."
                else -> null
            },
            direccion = when {
                f.direccion.isBlank() -> "La dirección es obligatoria."
                f.direccion.trim().length < 5 -> "Ingresa una dirección más completa."
                else -> null
            },
            supervisor = if (f.supervisor.isBlank()) "Selecciona un supervisor." else null,
            radio = when {
                radio == null -> "Ingresa el radio en metros (solo números)."
                radio !in RADIO_MIN..RADIO_MAX -> "El radio debe estar entre $RADIO_MIN y $RADIO_MAX m."
                else -> null
            },
            latitud = when {
                latitud == null -> "Ingresa la latitud del centro."
                latitud !in -90.0..90.0 -> "La latitud debe estar entre -90 y 90."
                else -> null
            },
            longitud = when {
                longitud == null -> "Ingresa la longitud del centro."
                longitud !in -180.0..180.0 -> "La longitud debe estar entre -180 y 180."
                else -> null
            }
        )
    }

    fun validarAviso(f: FormularioAviso): ErroresAviso = ErroresAviso(
        destinatario = if (f.destinatario.isBlank()) "Selecciona los destinatarios." else null,
        titulo = when {
            f.titulo.isBlank() -> "El título es obligatorio."
            f.titulo.trim().length < 3 -> "El título debe tener al menos 3 caracteres."
            f.titulo.trim().length > 60 -> "El título no puede superar 60 caracteres."
            else -> null
        },
        mensaje = when {
            f.mensaje.isBlank() -> "El mensaje es obligatorio."
            f.mensaje.trim().length < 10 -> "El mensaje debe tener al menos 10 caracteres."
            f.mensaje.trim().length > 300 -> "El mensaje no puede superar 300 caracteres."
            else -> null
        }
    )

    fun validarMotivoRechazo(motivo: String): String? = when {
        motivo.isBlank() -> "El motivo es obligatorio."
        motivo.trim().length < MIN_MOTIVO -> "Mínimo $MIN_MOTIVO caracteres."
        else -> null
    }
}
