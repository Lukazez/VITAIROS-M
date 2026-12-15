package cl.duoc.vitairosm.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kotlin.jvm.JvmSuppressWildcards

@Dao
interface UsuarioDao {
    @JvmSuppressWildcards
    @Query("SELECT * FROM usuarios WHERE correo = :correo")
    suspend fun buscarPorCorreo(correo: String): UsuarioEntity?

    @Query("SELECT COUNT(*) FROM usuarios")
    @JvmSuppressWildcards
    suspend fun contarUsuarios(): Int

    @JvmSuppressWildcards
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registrarUsuario(usuario: UsuarioEntity): Long

    @Query("UPDATE usuarios SET nombre = :nombre, correo = :correo WHERE id = :id")
    @JvmSuppressWildcards
    suspend fun actualizarPerfil(id: Int, nombre: String, correo: String): Int

    @Query("SELECT id, nombre, correo, rol FROM usuarios ORDER BY nombre COLLATE NOCASE")
    fun observarUsuarios(): Flow<List<UsuarioResumen>>

    @Query("UPDATE usuarios SET rol = :rol WHERE id = :id")
    @JvmSuppressWildcards
    suspend fun actualizarRol(id: Int, rol: String): Int

}
