package com.example.smartvolt.model.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.model.domain.RegistroMarca
import com.example.smartvolt.model.domain.TipoMarca

/**
 * Tabla local de marcas de asistencia.
 * Room guarda los enums por su nombre (p. ej. "ENTRADA") sin necesidad de TypeConverter.
 */
@Entity(tableName = "marcas")
data class MarcaEntity(
    @PrimaryKey val id: String,
    val tipo: TipoMarca,
    val hora: String,
    val fecha: String,
    val ubicacionFaena: String,
    val estado: EstadoMarca,
    val sincronizada: Boolean,
    val creadoEn: Long,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val precisionMetros: Float? = null,
    @ColumnInfo(defaultValue = "0")
    val esSimulada: Boolean = false
)

// Conversión entre el modelo de dominio y la entidad de base de datos
fun MarcaEntity.toModel(): RegistroMarca = RegistroMarca(
    id = id,
    tipo = tipo,
    hora = hora,
    fecha = fecha,
    ubicacionFaena = ubicacionFaena,
    estado = estado
)

fun RegistroMarca.toEntity(sincronizada: Boolean, creadoEn: Long): MarcaEntity = MarcaEntity(
    id = id,
    tipo = tipo,
    hora = hora,
    fecha = fecha,
    ubicacionFaena = ubicacionFaena,
    estado = estado,
    sincronizada = sincronizada,
    creadoEn = creadoEn
)