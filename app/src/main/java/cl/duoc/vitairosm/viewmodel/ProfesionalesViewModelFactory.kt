package cl.duoc.vitairosm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.vitairosm.model.CitaDao

class ProfesionalesViewModelFactory(
    private val citaDao: CitaDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfesionalesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfesionalesViewModel(citaDao) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}