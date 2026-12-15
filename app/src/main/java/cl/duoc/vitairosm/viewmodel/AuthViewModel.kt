package cl.duoc.vitairosm.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairosm.model.UsuarioEntity
import cl.duoc.vitairosm.model.UsuarioResumen
import cl.duoc.vitairosm.model.UsuarioRol
import cl.duoc.vitairosm.model.remote.CuentaRemota
import cl.duoc.vitairosm.model.remote.ClientesUsuarios
import cl.duoc.vitairosm.model.remote.LoginUsuarioRequest
import cl.duoc.vitairosm.model.remote.PerfilUsuarioRequest
import cl.duoc.vitairosm.model.remote.RegistroUsuarioRequest
import cl.duoc.vitairosm.model.remote.RolUsuarioRequest
import cl.duoc.vitairosm.model.remote.UsuariosApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class AuthViewModel(private val usuariosApi: UsuariosApi = ClientesUsuarios.api) : ViewModel() {
    private var tokenSesion: String? = null

    var correo by mutableStateOf("")
        private set
    var contrasena by mutableStateOf("")
        private set
    var nombre by mutableStateOf("")
        private set
    var errorCorreo by mutableStateOf<String?>(null)
        private set
    var errorContrasena by mutableStateOf<String?>(null)
        private set
    var errorNombre by mutableStateOf<String?>(null)
        private set
    var mensajeError by mutableStateOf("")
        private set
    var mensajeExito by mutableStateOf("")
        private set
    var procesando by mutableStateOf(false)
        private set
    var usuarioLogueado by mutableStateOf<UsuarioEntity?>(null)
        private set
    var cuentas by mutableStateOf<List<UsuarioResumen>>(emptyList())
        private set

    fun actualizarCorreo(valor: String) { correo = valor; errorCorreo = null; mensajeError = ""; mensajeExito = "" }
    fun actualizarContrasena(valor: String) { contrasena = valor; errorContrasena = null; mensajeError = ""; mensajeExito = "" }
    fun actualizarNombre(valor: String) { nombre = valor; errorNombre = null; mensajeError = ""; mensajeExito = "" }

    fun limpiarMensajes() {
        errorCorreo = null
        errorContrasena = null
        errorNombre = null
        mensajeError = ""
        mensajeExito = ""
    }

    private fun validar(esRegistro: Boolean): Boolean {
        limpiarMensajes()
        errorNombre = if (esRegistro) AuthValidation.nombre(nombre) else null
        errorCorreo = if (esRegistro) AuthValidation.correo(correo)
            else if (correo.isBlank()) "Ingresa tu correo" else null
        errorContrasena = AuthValidation.contrasena(contrasena, esRegistro)
        return errorNombre == null && errorCorreo == null && errorContrasena == null
    }

    fun registrarUsuario() {
        if (procesando || !validar(true)) return
        val request = RegistroUsuarioRequest(nombre.trim(), correo.trim(), contrasena.trim())
        procesando = true
        viewModelScope.launch {
            try {
                usuariosApi.registrar(request)
                contrasena = ""
                mensajeExito = "Cuenta creada como Usuario. Inicia sesión para continuar."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensajeError = when (e) {
                    is HttpException -> if (e.code() == 409) "El correo ya está registrado." else "No se pudo crear la cuenta. Revisa los datos."
                    is IOException -> "No hay conexión con el servicio de cuentas. Inícialo y revisa la dirección configurada."
                    else -> "No se pudo crear la cuenta. Intenta nuevamente."
                }
            } finally {
                procesando = false
            }
        }
    }

    fun iniciarSesion() {
        if (procesando || !validar(false)) return
        val request = LoginUsuarioRequest(correo.trim(), contrasena.trim())
        procesando = true
        viewModelScope.launch {
            try {
                val sesion = usuariosApi.iniciarSesion(request)
                tokenSesion = sesion.token
                contrasena = ""
                usuarioLogueado = UsuarioEntity(
                    id = sesion.id,
                    nombre = sesion.nombre,
                    correo = sesion.correo,
                    contrasena = "",
                    rol = sesion.rol
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensajeError = when (e) {
                    is HttpException -> if (e.code() == 401) "Credenciales incorrectas" else "El servicio rechazó el inicio de sesión."
                    is IOException -> "No hay conexión con el servicio de cuentas. Inícialo y revisa la dirección configurada."
                    else -> "No se pudo iniciar sesión. Intenta nuevamente."
                }
            } finally {
                procesando = false
            }
        }
    }

    fun iniciarComoInvitado() {
        tokenSesion = null
        cuentas = emptyList()
        usuarioLogueado = UsuarioEntity(
            id = -1,
            nombre = "Invitado",
            correo = "",
            contrasena = "",
            rol = UsuarioRol.INVITADO.name
        )
    }

    fun actualizarPerfil(nombre: String, correo: String, alTerminar: (Boolean) -> Unit) {
        val actual = usuarioLogueado ?: return
        val nombreLimpio = nombre.trim()
        val correoLimpio = correo.trim()
        val error = AuthValidation.nombre(nombreLimpio) ?: AuthValidation.correo(correoLimpio)
        if (actual.rol == UsuarioRol.INVITADO.name || tokenSesion == null) {
            alTerminar(false)
            return
        }
        if (procesando || error != null) {
            mensajeError = error ?: "Espera a que termine la operación actual."
            alTerminar(false)
            return
        }
        procesando = true
        mensajeError = ""
        viewModelScope.launch {
            try {
                val respuesta = usuariosApi.actualizarPerfil(
                    authorization(), actual.id, PerfilUsuarioRequest(nombreLimpio, correoLimpio)
                )
                usuarioLogueado = respuesta.toEntity()
                mensajeExito = "Perfil actualizado."
                alTerminar(true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensajeError = when (e) {
                    is HttpException -> if (e.code() == 409) "Ese correo ya está asociado a otra cuenta." else "No se pudo actualizar el perfil."
                    is IOException -> "No hay conexión con el servicio de cuentas."
                    else -> "No se pudo actualizar el perfil. Intenta nuevamente."
                }
                alTerminar(false)
            } finally {
                procesando = false
            }
        }
    }

    fun cargarCuentas() {
        if (usuarioLogueado?.rol != UsuarioRol.ADMINISTRADOR.name || procesando) return
        procesando = true
        viewModelScope.launch {
            try {
                cuentas = usuariosApi.listar(authorization()).map { it.toResumen() }
                mensajeError = ""
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensajeError = "No se pudo cargar la lista. Revisa que el servicio de cuentas esté activo."
            } finally {
                procesando = false
            }
        }
    }

    suspend fun cambiarRolUsuario(id: Int, rol: UsuarioRol): Boolean {
        if (usuarioLogueado?.rol != UsuarioRol.ADMINISTRADOR.name || id == usuarioLogueado?.id || rol == UsuarioRol.INVITADO) return false
        return try {
            val actualizada = usuariosApi.cambiarRol(authorization(), id, RolUsuarioRequest(rol.name)).toResumen()
            cuentas = cuentas.map { if (it.id == id) actualizada else it }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            mensajeError = "No se pudo cambiar el rol. Verifica tu sesión y el servicio de cuentas."
            false
        }
    }

    suspend fun eliminarCuentaUsuario(id: Int): Boolean {
        if (usuarioLogueado?.rol != UsuarioRol.ADMINISTRADOR.name || id == usuarioLogueado?.id) return false
        return try {
            usuariosApi.eliminarCuenta(authorization(), id)
            cuentas = cuentas.filterNot { it.id == id }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            mensajeError = "No se pudo eliminar la cuenta. Verifica tu sesión y el servicio de cuentas."
            false
        }
    }

    private fun authorization(): String = "Bearer ${tokenSesion ?: error("Sesión no iniciada") }"

    private fun CuentaRemota.toResumen() = UsuarioResumen(id, nombre, correo, rol)
    private fun CuentaRemota.toEntity() = UsuarioEntity(id, nombre, correo, "", rol)

    fun cerrarSesion() {
        usuarioLogueado = null
        tokenSesion = null
        correo = ""
        contrasena = ""
        nombre = ""
        cuentas = emptyList()
        limpiarMensajes()
    }
}
