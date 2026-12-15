package cl.duoc.vitairosm.model.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class RegistroUsuarioRequest(val nombre: String, val correo: String, val contrasena: String)
data class LoginUsuarioRequest(val correo: String, val contrasena: String)
data class PerfilUsuarioRequest(val nombre: String, val correo: String)
data class RolUsuarioRequest(val rol: String)

data class CuentaRemota(val id: Int, val nombre: String, val correo: String, val rol: String)
data class SesionRemota(val id: Int, val nombre: String, val correo: String, val rol: String, val token: String)

interface UsuariosApi {
    @POST("api/usuarios/registro")
    suspend fun registrar(@Body request: RegistroUsuarioRequest): CuentaRemota

    @POST("api/usuarios/login")
    suspend fun iniciarSesion(@Body request: LoginUsuarioRequest): SesionRemota

    @GET("api/usuarios")
    suspend fun listar(@Header("Authorization") autorizacion: String): List<CuentaRemota>

    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int,
        @Body request: RolUsuarioRequest
    ): CuentaRemota

    @PUT("api/usuarios/{id}/perfil")
    suspend fun actualizarPerfil(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int,
        @Body request: PerfilUsuarioRequest
    ): CuentaRemota

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarCuenta(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int
    )
}

object ClientesUsuarios {
    // En teléfono físico usa la IPv4 del computador; en emulador Android usa 10.0.2.2.
    private val host = if (android.os.Build.FINGERPRINT.startsWith("generic")) "10.0.2.2" else "192.168.1.104"
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("http://$host:8082/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: UsuariosApi by lazy { retrofit.create(UsuariosApi::class.java) }
}
