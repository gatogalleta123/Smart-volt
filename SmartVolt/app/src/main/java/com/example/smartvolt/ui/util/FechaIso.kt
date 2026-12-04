package com.example.smartvolt.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Fecha de hoy en formato yyyy-MM-dd (el mismo que usan los repositorios). */
fun hoyIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())