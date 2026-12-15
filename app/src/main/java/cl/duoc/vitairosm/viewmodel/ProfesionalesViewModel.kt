package cl.duoc.vitairosm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairosm.model.CitaEntity
import cl.duoc.vitairosm.model.remote.CitaReservaRequest
import cl.duoc.vitairosm.model.remote.ClientesRetrofit
import cl.duoc.vitairosm.model.remote.Profesional
import cl.duoc.vitairosm.model.remote.ProfesionalesApi
import cl.duoc.vitairosm.model.remote.ProfesionalRequest
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import retrofit2.HttpException

class ProfesionalesViewModel(
    private val profesionalesApi: ProfesionalesApi = ClientesRetrofit.profesionales
) : ViewModel() {

    private val _profesionales = MutableStateFlow(
        listOf(
            Profesional(1, "Dra. Maria Gomez", "Psicologia Clinica", listOf("09:30", "10:00", "11:30", "15:00")),
            Profesional(2, "Lic. Carlos Perez", "Orientación Emocional", listOf("10:00", "14:00", "15:00", "16:30")),
            Profesional(3, "Dra. Ana Fernandez", "Bienestar y Mindfulness", listOf("09:00", "11:00", "12:30", "17:00"))
        )
    )
    val profesionales = _profesionales.asStateFlow()
    var cargandoCatalogo by mutableStateOf(false)
        private set
    var errorCatalogo by mutableStateOf<String?>(null)
        private set
    var guardandoCatalogo by mutableStateOf(false)
        private set
    var cargandoCitas by mutableStateOf(false)
        private set
    var guardandoCita by mutableStateOf(false)
        private set
    var errorCitas by mutableStateOf<String?>(null)
        private set
    var mensajeCitas by mutableStateOf<String?>(null)
        private set

    private val _citas = MutableStateFlow<List<CitaEntity>>(emptyList())
    val citas: StateFlow<List<CitaEntity>> = _citas.asStateFlow()

    fun cargarProfesionales() {
        if (cargandoCatalogo) return
        cargandoCatalogo = true
        errorCatalogo = null
        viewModelScope.launch {
            try {
                val recibidos = profesionalesApi.listar()
                if (recibidos.isEmpty()) {
                    errorCatalogo = "El catálogo remoto está vacío. Se conservan los datos de demostración."
                } else {
                    _profesionales.value = recibidos
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorCatalogo = if (e is IOException) {
                    "No se pudo conectar con el servicio de profesionales. Se muestran datos de demostración."
                } else {
                    "El servicio de profesionales no respondió correctamente. Se muestran datos de demostración."
                }
            } finally {
                cargandoCatalogo = false
            }
        }
    }

    fun agendarCita(cita: CitaEntity) {
        if (guardandoCita) return
        val profesionalId = cita.profesionalId
        val usuarioId = cita.usuarioId
        if (profesionalId == null || usuarioId == null) {
            errorCitas = "No se pudo identificar al usuario o al profesional."
            return
        }
        guardandoCita = true
        errorCitas = null
        mensajeCitas = null
        viewModelScope.launch {
            try {
                val guardada = profesionalesApi.agendarCita(
                    CitaReservaRequest(
                        usuarioId = usuarioId,
                        usuarioNombre = cita.usuarioNombre,
                        usuarioCorreo = cita.usuarioCorreo,
                        profesionalId = profesionalId,
                        profesional = cita.profesional,
                        especialidad = cita.especialidad,
                        fecha = cita.fecha,
                        hora = cita.hora,
                        motivo = cita.motivo
                    )
                )
                _citas.update { lista -> listOf(guardada.aEntidad()) + lista }
                mensajeCitas = "Cita guardada en la base de datos del servicio."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorCitas = if (e is HttpException && e.code() == 409) {
                    "Ese horario ya fue reservado. Elige otra hora."
                } else if (e is IOException) {
                    "No se pudo guardar la cita. Revisa que el servicio de profesionales esté iniciado."
                } else {
                    "No se pudo guardar la cita. Revisa los datos e inténtalo nuevamente."
                }
            } finally {
                guardandoCita = false
            }
        }
    }

    fun cargarCitas(usuarioId: Int? = null) {
        if (cargandoCitas) return
        cargandoCitas = true
        errorCitas = null
        viewModelScope.launch {
            try {
                _citas.value = profesionalesApi.listarCitas(usuarioId).map { it.aEntidad() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorCitas = "No se pudieron cargar las citas. Revisa que el servicio de profesionales esté iniciado."
            } finally {
                cargandoCitas = false
            }
        }
    }

    fun guardarProfesional(id: Long?, request: ProfesionalRequest) {
        if (guardandoCatalogo) return
        guardandoCatalogo = true
        errorCatalogo = null
        viewModelScope.launch {
            try {
                if (id == null) profesionalesApi.crear(request) else profesionalesApi.actualizar(id, request)
                cargarProfesionales()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorCatalogo = "No se pudo guardar el profesional. Revisa que el servicio esté activo."
            } finally {
                guardandoCatalogo = false
            }
        }
    }

    fun eliminarProfesional(id: Long) {
        if (guardandoCatalogo) return
        guardandoCatalogo = true
        errorCatalogo = null
        viewModelScope.launch {
            try {
                profesionalesApi.eliminar(id)
                _profesionales.value = _profesionales.value.filterNot { it.id == id }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorCatalogo = "No se pudo eliminar el profesional. Revisa que el servicio esté activo."
            } finally {
                guardandoCatalogo = false
            }
        }
    }

    fun eliminarCita(cita: CitaEntity) {
        if (guardandoCita) return
        guardandoCita = true
        errorCitas = null
        mensajeCitas = null
        viewModelScope.launch {
            try {
                profesionalesApi.cancelarCita(cita.id)
                _citas.update { lista -> lista.filterNot { it.id == cita.id } }
                mensajeCitas = "Cita eliminada."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorCitas = "No se pudo eliminar la cita. Revisa la conexión con el servicio."
            } finally {
                guardandoCita = false
            }
        }
    }
}
