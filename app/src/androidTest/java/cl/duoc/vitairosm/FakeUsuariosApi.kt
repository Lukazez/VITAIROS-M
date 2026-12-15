package cl.duoc.vitairosm

import cl.duoc.vitairosm.model.remote.*

/** Reemplazo en memoria del servidor para probar los flujos Android sin red. */
class FakeUsuariosApi : UsuariosApi {
    private data class Usuario(
        val id: Int,
        var nombre: String,
        var correo: String,
        val clave: String,
        var rol: String
    )

    private val usuarios = linkedMapOf<Int, Usuario>()
    private val tokens = mutableMapOf<String, Int>()
    private var siguienteId = 1

    init {
        agregar("Administrador", "admin@vitairos.cl", "Vitairos2026", "ADMINISTRADOR")
        agregar("Orientador", "orientador@vitairos.cl", "Vitairos2026", "ORIENTADOR")
        agregar("Profesional", "profesional@vitairos.cl", "Vitairos2026", "PROFESIONAL")
        agregar("Usuario", "usuario@vitairos.cl", "Vitairos2026", "USUARIO")
    }

    override suspend fun registrar(request: RegistroUsuarioRequest): CuentaRemota {
        val usuario = agregar(request.nombre, request.correo, request.contrasena, "USUARIO")
        return usuario.cuenta()
    }

    override suspend fun iniciarSesion(request: LoginUsuarioRequest): SesionRemota {
        val usuario = usuarios.values.firstOrNull { it.correo.equals(request.correo, true) && it.clave == request.contrasena }
            ?: error("Credenciales incorrectas")
        val token = "session-${usuario.id}-${tokens.size}"
        tokens[token] = usuario.id
        return SesionRemota(usuario.id, usuario.nombre, usuario.correo, usuario.rol, token)
    }

    override suspend fun listar(autorizacion: String): List<CuentaRemota> {
        require(admin(autorizacion) > 0)
        return usuarios.values.map { it.cuenta() }
    }

    override suspend fun cambiarRol(autorizacion: String, id: Int, request: RolUsuarioRequest): CuentaRemota {
        val actual = admin(autorizacion)
        require(actual != id)
        val usuario = usuarios[id] ?: error("Cuenta no existe")
        usuario.rol = request.rol
        return usuario.cuenta()
    }

    override suspend fun actualizarPerfil(autorizacion: String, id: Int, request: PerfilUsuarioRequest): CuentaRemota {
        val solicitante = tokens[autorizacion.removePrefix("Bearer ")] ?: error("No hay sesión")
        require(solicitante == id || usuarios[solicitante]?.rol == "ADMINISTRADOR")
        val usuario = usuarios[id] ?: error("Cuenta no existe")
        usuario.nombre = request.nombre
        usuario.correo = request.correo
        return usuario.cuenta()
    }

    override suspend fun eliminarCuenta(autorizacion: String, id: Int) {
        val actual = admin(autorizacion)
        require(actual != id)
        require(usuarios.remove(id) != null)
    }

    fun cuenta(correo: String): CuentaRemota? = usuarios.values.firstOrNull { it.correo == correo }?.cuenta()

    private fun admin(autorizacion: String): Int {
        val id = tokens[autorizacion.removePrefix("Bearer ")] ?: error("No hay sesión")
        require(usuarios[id]?.rol == "ADMINISTRADOR")
        return id
    }

    private fun agregar(nombre: String, correo: String, clave: String, rol: String): Usuario {
        val usuario = Usuario(siguienteId++, nombre.trim(), correo.trim().lowercase(), clave, rol)
        usuarios[usuario.id] = usuario
        return usuario
    }

    private fun Usuario.cuenta() = CuentaRemota(id, nombre, correo, rol)
}
