package cl.duoc.vitairosm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairosm.model.CitaDao
import cl.duoc.vitairosm.model.CitaEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfesionalesViewModel(
    private val citaDao: CitaDao
) : ViewModel() {

    val citas: StateFlow<List<CitaEntity>> = citaDao.observarCitas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun agendarCita(cita: CitaEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            citaDao.insertarCita(cita)
        }
    }

    fun eliminarCita(cita: CitaEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            citaDao.eliminarCita(cita)
        }
    }
}