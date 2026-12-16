package cl.duoc.vitairosm

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.lifecycle.ViewModelStore
import cl.duoc.vitairosm.model.*
import cl.duoc.vitairosm.viewmodel.*
import cl.duoc.vitairosm.worker.ReminderScheduler
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class CompletionFlowTest {
    private class FakeDao : RegistroDao {
        var fail = false
        var calls = 0
        var last: RegistroEntity? = null
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        override fun agregarRegistro(registro: RegistroEntity): Long {
            calls++; entered.countDown()
            check(release.await(5, TimeUnit.SECONDS))
            if (fail) error("Fallo simulado")
            last = registro; return 1
        }
        override fun obtenerHistorial(usuarioId: Int): Flow<List<RegistroEntity>> = flowOf(emptyList())
        override fun eliminarRegistro(registroId: Int, usuarioId: Int) = 0
    }
    @Test fun validaSinGuardarYRecuperaErrorSinPerderDatos() = runBlocking {
        val dao = FakeDao(); val store = ViewModelStore()
        val model = withContext(Dispatchers.Main) { CheckInViewModel(dao, 7).also { store.put("test", it) } }
        try {
            var callbacks = 0
            withContext(Dispatchers.Main) {
                model.guardarRegistro { callbacks++ }
                assertNotNull(model.errorAnimo)
                model.actualizarAnimo("Bien"); model.actualizarNota("x".repeat(CheckInValidation.MAX_NOTE + 1))
                model.guardarRegistro { callbacks++ }; assertNotNull(model.errorNota)
                assertEquals(0, dao.calls)
                model.actualizarNota("Mi nota"); dao.fail = true
                model.guardarRegistro { callbacks++ }
                model.guardarRegistro { callbacks++ }
                assertTrue(model.guardando)
            }
            check(dao.entered.await(5, TimeUnit.SECONDS)); dao.release.countDown()
            withTimeout(5_000) { while (withContext(Dispatchers.Main) { model.guardando }) delay(10) }
            withContext(Dispatchers.Main) {
                assertEquals(1, dao.calls); assertEquals(0, callbacks)
                assertEquals("Mi nota", model.nota); assertNotNull(model.mensajeError)
                dao.fail = false; model.guardarRegistro { callbacks++ }
            }
            withTimeout(5_000) { while (withContext(Dispatchers.Main) { model.guardando }) delay(10) }
            assertEquals(7, dao.last!!.usuarioId)
            assertEquals("Mi nota", dao.last!!.nota)
            assertEquals(1, callbacks)
        } finally { dao.release.countDown(); withContext(Dispatchers.Main) { store.clear() } }
    }
    @Test fun cuentasRemotasRegistranComoUsuarioEditanPerfilYAdminAsignaRoles() = runBlocking {
        val api = FakeUsuariosApi()
        val store = ViewModelStore()
        val model = withContext(Dispatchers.Main) { AuthViewModel(api).also { store.put("test", it) } }
        try {
            withContext(Dispatchers.Main) {
                model.actualizarNombre("Prueba"); model.actualizarCorreo("prueba@ejemplo.cl")
                model.actualizarContrasena("clave1234"); model.registrarUsuario()
            }
            withTimeout(10_000) { while (withContext(Dispatchers.Main) { model.procesando }) delay(20) }
            assertTrue(withContext(Dispatchers.Main) { model.mensajeExito.contains("Usuario") })
            assertEquals(UsuarioRol.USUARIO.name, api.cuenta("prueba@ejemplo.cl")!!.rol)

            withContext(Dispatchers.Main) { model.actualizarContrasena("clave1234"); model.iniciarSesion() }
            withTimeout(10_000) { while (withContext(Dispatchers.Main) { model.procesando }) delay(20) }
            val userId = withContext(Dispatchers.Main) { model.usuarioLogueado!!.id }
            var perfilActualizado = false
            withContext(Dispatchers.Main) {
                model.actualizarPerfil("Prueba Editada", "editada@ejemplo.cl") { perfilActualizado = it }
                assertTrue(model.cambiarRolUsuario(userId, UsuarioRol.ORIENTADOR).not())
            }
            withTimeout(10_000) { while (withContext(Dispatchers.Main) { model.procesando }) delay(20) }
            assertTrue(perfilActualizado)
            assertEquals("Prueba Editada", api.cuenta("editada@ejemplo.cl")!!.nombre)

            withContext(Dispatchers.Main) {
                model.cerrarSesion(); assertNull(model.usuarioLogueado); assertEquals("", model.contrasena)
                model.actualizarCorreo("admin@vitairos.cl")
                model.actualizarContrasena("Vitairos2026")
                model.iniciarSesion()
            }
            withTimeout(10_000) { while (withContext(Dispatchers.Main) { model.procesando }) delay(20) }
            withContext(Dispatchers.Main) { model.cargarCuentas() }
            withTimeout(10_000) { while (withContext(Dispatchers.Main) { model.procesando }) delay(20) }
            val usuario = withContext(Dispatchers.Main) { model.cuentas.first { it.correo == "editada@ejemplo.cl" } }
            assertEquals(UsuarioRol.USUARIO.name, usuario.rol)
            assertTrue(withContext(Dispatchers.Main) { model.cambiarRolUsuario(usuario.id, UsuarioRol.ORIENTADOR) })
            assertEquals(UsuarioRol.ORIENTADOR.name, api.cuenta("editada@ejemplo.cl")!!.rol)
        } finally { withContext(Dispatchers.Main) { store.clear() } }
    }

    @Test fun recordatorioEsPeriodicoDe24Horas() {
        val spec = ReminderScheduler.dailyRequest().workSpec
        assertEquals(TimeUnit.HOURS.toMillis(24), spec.intervalDuration)
        assertEquals(TimeUnit.HOURS.toMillis(24), spec.initialDelay)
    }
}
