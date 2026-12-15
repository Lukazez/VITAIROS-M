package cl.duoc.vitairosm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.vitairosm.model.remote.ClientesUsuarios
import cl.duoc.vitairosm.model.remote.UsuariosApi

class AuthViewModelFactory(private val usuariosApi: UsuariosApi = ClientesUsuarios.api) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(usuariosApi) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}
