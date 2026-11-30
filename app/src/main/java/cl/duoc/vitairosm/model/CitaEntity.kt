package cl.duoc.vitairosm.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "citas")
data class CitaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profesional: String,
    val especialidad: String,
    val fecha: String,
    val hora: String,
    val motivo: String
)