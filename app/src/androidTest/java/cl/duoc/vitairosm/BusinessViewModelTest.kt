package cl.duoc.vitairosm

import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.vitairosm.model.AppDatabase
import cl.duoc.vitairosm.model.CitaDao
import cl.duoc.vitairosm.model.CitaEntity
import cl.duoc.vitairosm.model.RegistroDao
import cl.duoc.vitairosm.model.RegistroEntity
import cl.duoc.vitairosm.model.remote.*
import cl.duoc.vitairosm.viewmodel.HomeViewModel
import cl.duoc.vitairosm.viewmodel.ProfesionalesViewModel
import cl.duoc.vitairosm.viewmodel.RecursosViewModel
import com.google.gson.JsonParser
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class BusinessViewModelTest {
    private class FakeRecursosApi : RecursoApi {
        val data = mutableListOf<RecursoRemoto>()
        var falloLectura: Exception? = null
        var falloEscritura: Exception? = null
        private var nextId = 1L
        override suspend fun listar(): List<RecursoRemoto> {
            falloLectura?.let { throw it }
            return data.toList()
        }
        override suspend fun obtener(id: Long) = data.first { it.id == id }
        override suspend fun crear(recurso: RecursoRequest): RecursoRemoto {
            falloEscritura?.let { throw it }
            return recurso.toRemote(nextId++).also(data::add)
        }
        override suspend fun actualizar(id: Long, recurso: RecursoRequest): RecursoRemoto {
            falloEscritura?.let { throw it }
            val updated = recurso.toRemote(id)
            data[data.indexOfFirst { it.id == id }] = updated
            return updated
        }
        override suspend fun eliminar(id: Long) { falloEscritura?.let { throw it }; data.removeAll { it.id == id } }
        private fun RecursoRequest.toRemote(id: Long) = RecursoRemoto(id, titulo, descripcion, categoria, emoji, duracion, pasos)
    }

    private class FakeFrasesApi(
        private val payload: com.google.gson.JsonElement = JsonParser.parseString(
            """{"quotes":[{"text":"Vive el presente","author":"marco_aurelio"}]}"""
        ),
        private val falla: Boolean = false
    ) : FrasesEstoicasApi {
        override suspend fun obtenerCitas(): com.google.gson.JsonElement {
            if (falla) error("Servicio externo caído")
            return payload
        }
    }

    private class FakeProfesionalesApi : ProfesionalesApi {
        val data = mutableListOf(Profesional(1, "Dra. Uno", "Orientación", listOf("09:00")))
        val citas = mutableListOf<CitaRemota>()
        var falloLectura: Exception? = null
        var falloEscritura: Exception? = null
        private var nextId = 2L
        private var nextCitaId = 1L
        override suspend fun listar(): List<Profesional> {
            falloLectura?.let { throw it }
            return data.toList()
        }
        override suspend fun obtener(id: Long) = data.first { it.id == id }
        override suspend fun crear(profesional: ProfesionalRequest): Profesional {
            falloEscritura?.let { throw it }
            return profesional.toRemote(nextId++).also(data::add)
        }
        override suspend fun actualizar(id: Long, profesional: ProfesionalRequest): Profesional {
            falloEscritura?.let { throw it }
            val updated = profesional.toRemote(id)
            data[data.indexOfFirst { it.id == id }] = updated
            return updated
        }
        override suspend fun eliminar(id: Long) { falloEscritura?.let { throw it }; data.removeAll { it.id == id } }
        override suspend fun listarCitas(usuarioId: Int?): List<CitaRemota> =
            if (usuarioId == null) citas.toList() else citas.filter { it.usuarioId == usuarioId }
        override suspend fun agendarCita(cita: CitaReservaRequest): CitaRemota {
            falloEscritura?.let { throw it }
            return CitaRemota(nextCitaId++, cita.usuarioId, cita.usuarioNombre, cita.usuarioCorreo,
                cita.profesionalId, cita.profesional, cita.especialidad, cita.fecha, cita.hora,
                cita.motivo, "AGENDADA").also(citas::add)
        }
        override suspend fun cancelarCita(id: Long) {
            falloEscritura?.let { throw it }
            citas.removeAll { it.id == id }
        }
        private fun ProfesionalRequest.toRemote(id: Long) = Profesional(id, nombre, especialidad, horarios)
    }

    private class FakeCitaDao : CitaDao {
        private val data = MutableStateFlow<List<CitaEntity>>(emptyList())
        override fun observarCitas(): Flow<List<CitaEntity>> = data
        override fun insertarCita(cita: CitaEntity): Long {
            data.value = data.value + cita.copy(id = (data.value.size + 1).toLong())
            return data.value.last().id
        }
        override fun eliminarCita(cita: CitaEntity): Int {
            val oldSize = data.value.size
            data.value = data.value.filterNot { it.id == cita.id }
            return oldSize - data.value.size
        }
    }

    private class FakeRegistroDao : RegistroDao {
        val registros = MutableStateFlow(listOf(RegistroEntity(id = 1, animo = "Bien", categoria = "", nota = "", usuarioId = 4)))
        var falla = false
        override fun agregarRegistro(registro: RegistroEntity) = 1L
        override fun obtenerHistorial(usuarioId: Int): Flow<List<RegistroEntity>> = registros
        override fun eliminarRegistro(registroId: Int, usuarioId: Int): Int {
            if (falla) error("Fallo de base de datos")
            val anterior = registros.value.size
            registros.value = registros.value.filterNot { it.id == registroId && it.usuarioId == usuarioId }
            return anterior - registros.value.size
        }
    }

    @Test fun recursosCarganAdministranYMuestranErroresDeRed() = runBlocking {
        val api = FakeRecursosApi()
        val store = ViewModelStore()
        val vm = withContext(Dispatchers.Main) { RecursosViewModel(api, FakeFrasesApi()).also { store.put("recursos", it) } }
        try {
            waitFor { withContext(Dispatchers.Main) { vm.frase != null } }
            withContext(Dispatchers.Main) { vm.cargarRecursos() }
            waitFor { withContext(Dispatchers.Main) { !vm.cargandoRecursos } }
            assertTrue(withContext(Dispatchers.Main) { vm.recursos.isEmpty() })

            val request = RecursoRequest("Pausa", "Respira", "Bienestar", "🌱", "2 min", listOf("Inhala"))
            withContext(Dispatchers.Main) { vm.crearRecurso(request) }
            waitFor { withContext(Dispatchers.Main) { vm.recursos.isNotEmpty() && !vm.guardando } }
            assertEquals("Pausa", withContext(Dispatchers.Main) { vm.recursos.single().titulo })
            assertEquals("Recurso agregado.", withContext(Dispatchers.Main) { vm.mensaje })

            withContext(Dispatchers.Main) { vm.actualizarRecurso(1, request.copy(titulo = "Pausa breve")) }
            waitFor { withContext(Dispatchers.Main) { vm.recursos.firstOrNull()?.titulo == "Pausa breve" && !vm.guardando } }
            assertEquals("Pausa breve", withContext(Dispatchers.Main) { vm.recursos.single().titulo })

            withContext(Dispatchers.Main) { vm.eliminarRecurso(1) }
            waitFor { withContext(Dispatchers.Main) { vm.recursos.isEmpty() && !vm.guardando } }

            api.falloLectura = IOException("sin red")
            withContext(Dispatchers.Main) { vm.cargarRecursos() }
            waitFor { withContext(Dispatchers.Main) { vm.errorRecursos != null } }
            assertTrue(withContext(Dispatchers.Main) { vm.errorRecursos!!.contains("conexión") })

            api.falloLectura = null
            api.falloEscritura = IOException("sin escritura")
            withContext(Dispatchers.Main) { vm.crearRecurso(request) }
            waitFor { withContext(Dispatchers.Main) { vm.errorRecursos != null && !vm.guardando } }
            assertTrue(withContext(Dispatchers.Main) { vm.errorRecursos!!.contains("conexión") })
        } finally { withContext(Dispatchers.Main) { store.clear() } }
    }

    @Test fun frasesVaciasYApiCaidaMuestranMensajesDeError() = runBlocking {
        val vacias = RecursosViewModel(FakeRecursosApi(), FakeFrasesApi(JsonParser.parseString("""{"quotes": []}""")))
        val storeVacias = ViewModelStore()
        withContext(Dispatchers.Main) { storeVacias.put("vacias", vacias) }
        try {
            waitFor { withContext(Dispatchers.Main) { vacias.errorFrase != null } }
            assertTrue(withContext(Dispatchers.Main) { vacias.errorFrase!!.contains("No se encontraron") })
        } finally { withContext(Dispatchers.Main) { storeVacias.clear() } }

        val caida = RecursosViewModel(FakeRecursosApi(), FakeFrasesApi(falla = true))
        val storeCaida = ViewModelStore()
        withContext(Dispatchers.Main) { storeCaida.put("caida", caida) }
        try {
            waitFor { withContext(Dispatchers.Main) { caida.errorFrase != null } }
            assertTrue(withContext(Dispatchers.Main) { caida.errorFrase!!.contains("Revisa tu conexión") })
        } finally { withContext(Dispatchers.Main) { storeCaida.clear() } }
    }

    @Test fun profesionalesCarganAgendanEditanEliminanYReportanFalla() = runBlocking {
        val api = FakeProfesionalesApi()
        val store = ViewModelStore()
        val vm = withContext(Dispatchers.Main) { ProfesionalesViewModel(api).also { store.put("profesionales", it) } }
        try {
            withContext(Dispatchers.Main) { vm.cargarProfesionales() }
            waitFor { withContext(Dispatchers.Main) { !vm.cargandoCatalogo } }
            assertEquals("Dra. Uno", withContext(Dispatchers.Main) { vm.profesionales.value.single().nombre })

            val cita = CitaEntity(profesional = "Dra. Uno", especialidad = "Orientación", fecha = "20/12/2026", hora = "09:00", motivo = "Apoyo", usuarioId = 7, usuarioNombre = "David", usuarioCorreo = "david@ejemplo.cl", profesionalId = 1)
            withContext(Dispatchers.Main) { vm.agendarCita(cita) }
            assertEquals(1, withTimeout(5_000) { vm.citas.first { it.size == 1 }.size })

            val request = ProfesionalRequest("Dra. Dos", "Psicología", listOf("10:00"))
            withContext(Dispatchers.Main) { vm.guardarProfesional(null, request) }
            waitFor { withContext(Dispatchers.Main) { vm.profesionales.value.size == 2 && !vm.guardandoCatalogo } }
            assertEquals("Dra. Dos", withContext(Dispatchers.Main) { vm.profesionales.value.last().nombre })

            withContext(Dispatchers.Main) { vm.guardarProfesional(2, request.copy(nombre = "Dra. Tres")) }
            waitFor { withContext(Dispatchers.Main) { vm.profesionales.value.lastOrNull()?.nombre == "Dra. Tres" && !vm.guardandoCatalogo } }
            assertEquals("Dra. Tres", withContext(Dispatchers.Main) { vm.profesionales.value.last().nombre })

            withContext(Dispatchers.Main) { vm.eliminarProfesional(2) }
            waitFor { withContext(Dispatchers.Main) { vm.profesionales.value.size == 1 && !vm.guardandoCatalogo } }
            assertEquals(1, withContext(Dispatchers.Main) { vm.profesionales.value.size })

            api.falloLectura = IOException("sin red")
            withContext(Dispatchers.Main) { vm.cargarProfesionales() }
            waitFor { withContext(Dispatchers.Main) { vm.errorCatalogo != null } }
            assertTrue(withContext(Dispatchers.Main) { vm.errorCatalogo!!.contains("demostración") })

            api.falloLectura = null
            api.falloEscritura = IOException("sin escritura")
            withContext(Dispatchers.Main) { vm.eliminarProfesional(1) }
            waitFor { withContext(Dispatchers.Main) { vm.errorCatalogo?.contains("No se pudo eliminar") == true && !vm.guardandoCatalogo } }
        } finally { withContext(Dispatchers.Main) { store.clear() } }
    }

    @Test fun historialPermiteBorrarYConservaErrorSiFalla() = runBlocking {
        val dao = FakeRegistroDao()
        val store = ViewModelStore()
        val vm = withContext(Dispatchers.Main) { HomeViewModel(dao, 4).also { store.put("inicio", it) } }
        try {
            assertEquals(1, withTimeout(5_000) { vm.historial.first { it.size == 1 }.size })
            withContext(Dispatchers.Main) { vm.borrarRegistro(1) }
            waitFor { withContext(Dispatchers.Main) { vm.historial.value.isEmpty() && !vm.borrando } }
            assertTrue(withContext(Dispatchers.Main) { vm.historial.value.isEmpty() })

            dao.registros.value = listOf(RegistroEntity(id = 2, animo = "Bien", categoria = "", nota = "", usuarioId = 4))
            dao.falla = true
            withContext(Dispatchers.Main) { vm.borrarRegistro(2) }
            waitFor { withContext(Dispatchers.Main) { vm.mensajeError != null } }
            assertEquals(2, withContext(Dispatchers.Main) { vm.historial.value.single().id })
        } finally { withContext(Dispatchers.Main) { store.clear() } }
    }

    private suspend fun waitFor(check: suspend () -> Boolean) {
        withTimeout(30_000) { while (!check()) delay(10) }
    }
}
