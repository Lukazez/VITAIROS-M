package cl.duoc.vitairosm

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.vitairosm.model.AppDatabase
import cl.duoc.vitairosm.model.UsuarioEntity
import cl.duoc.vitairosm.model.UsuarioRol
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UsuarioStorageTest {
    @Test fun rolDesconocidoUsaPermisosBasicosYDatabaseComparteInstancia() {
        assertEquals(UsuarioRol.USUARIO, UsuarioRol.desde("ROL_NO_RECONOCIDO"))
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val first = AppDatabase.getInstance(context)
        val second = AppDatabase.getInstance(context)
        assertSame(first, second)
    }

    @Test fun actualizaPerfilRolYListaSinExponerContrasena() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.usuarioDao()
            val id = dao.registrarUsuario(
                UsuarioEntity(nombre = "Ana", correo = "ana@ejemplo.cl", contrasena = "hash-secreto")
            ).toInt()

            assertEquals(1, dao.actualizarPerfil(id, "Ana Pérez", "ana.perez@ejemplo.cl"))
            assertEquals(1, dao.actualizarRol(id, UsuarioRol.ORIENTADOR.name))
            val guardado = dao.buscarPorCorreo("ana.perez@ejemplo.cl")!!
            assertEquals("Ana Pérez", guardado.nombre)
            assertEquals("hash-secreto", guardado.contrasena)
            assertEquals(UsuarioRol.ORIENTADOR.name, guardado.rol)

            val resumen = dao.observarUsuarios().first().single()
            assertEquals(id, resumen.id)
            assertEquals("Ana Pérez", resumen.nombre)
            assertEquals("ana.perez@ejemplo.cl", resumen.correo)
            assertEquals(UsuarioRol.ORIENTADOR.name, resumen.rol)
        } finally {
            db.close()
        }
    }
}
