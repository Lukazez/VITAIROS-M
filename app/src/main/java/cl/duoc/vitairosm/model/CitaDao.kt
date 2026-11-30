package cl.duoc.vitairosm.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CitaDao {

    @Query("SELECT * FROM citas ORDER BY id DESC")
    fun observarCitas(): Flow<List<CitaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarCita(cita: CitaEntity): Long

    @Delete
    fun eliminarCita(cita: CitaEntity): Int
}