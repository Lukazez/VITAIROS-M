package cl.duoc.vitairosm.model.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import com.google.gson.JsonElement

data class RecursoRemoto(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val emoji: String,
    val duracion: String,
    val pasos: List<String>
)

data class RecursoRequest(
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val emoji: String,
    val duracion: String,
    val pasos: List<String>
)

interface RecursoApi {
    @GET("api/recursos")
    suspend fun listar(): List<RecursoRemoto>

    @GET("api/recursos/{id}")
    suspend fun obtener(@Path("id") id: Long): RecursoRemoto

    @POST("api/recursos")
    suspend fun crear(@Body recurso: RecursoRequest): RecursoRemoto

    @PUT("api/recursos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body recurso: RecursoRequest): RecursoRemoto

    @DELETE("api/recursos/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}

data class Profesional(
    val id: Long,
    val nombre: String,
    val especialidad: String,
    val horarios: List<String>
)

data class ProfesionalRequest(
    val nombre: String,
    val especialidad: String,
    val horarios: List<String>
)

data class CitaReservaRequest(
    val usuarioId: Int,
    val usuarioNombre: String,
    val usuarioCorreo: String,
    val profesionalId: Long,
    val profesional: String,
    val especialidad: String,
    val fecha: String,
    val hora: String,
    val motivo: String
)

data class CitaRemota(
    val id: Long,
    val usuarioId: Int,
    val usuarioNombre: String,
    val usuarioCorreo: String,
    val profesionalId: Long,
    val profesional: String,
    val especialidad: String,
    val fecha: String,
    val hora: String,
    val motivo: String,
    val estado: String
) {
    fun aEntidad() = cl.duoc.vitairosm.model.CitaEntity(
        id = id,
        profesional = profesional,
        especialidad = especialidad,
        fecha = fecha,
        hora = hora,
        motivo = motivo,
        usuarioId = usuarioId,
        usuarioNombre = usuarioNombre,
        usuarioCorreo = usuarioCorreo,
        profesionalId = profesionalId
    )
}

interface ProfesionalesApi {
    @GET("api/profesionales")
    suspend fun listar(): List<Profesional>

    @GET("api/profesionales/{id}")
    suspend fun obtener(@Path("id") id: Long): Profesional

    @POST("api/profesionales")
    suspend fun crear(@Body profesional: ProfesionalRequest): Profesional

    @PUT("api/profesionales/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body profesional: ProfesionalRequest): Profesional

    @DELETE("api/profesionales/{id}")
    suspend fun eliminar(@Path("id") id: Long)

    @GET("api/citas")
    suspend fun listarCitas(@Query("usuarioId") usuarioId: Int? = null): List<CitaRemota>

    @POST("api/citas")
    suspend fun agendarCita(@Body cita: CitaReservaRequest): CitaRemota

    @DELETE("api/citas/{id}")
    suspend fun cancelarCita(@Path("id") id: Long)
}

interface FrasesEstoicasApi {
    @GET("quotes/")
    suspend fun obtenerCitas(): JsonElement
}

data class FraseEstoica(
    val texto: String,
    val autor: String,
    val obra: String?
)

object ClientesRetrofit {
    // Emulador: 10.0.2.2. En un teléfono, reemplazar por la IPv4 del computador.
    private const val HOST_SERVICIOS = "192.168.1.104"
    private const val URL_RECURSOS = "http://$HOST_SERVICIOS:8080/"
    private const val URL_PROFESIONALES = "http://$HOST_SERVICIOS:8081/"
    private const val URL_FRASES = "https://frasesestoicas.com/api/v1/"

    val recursos: RecursoApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_RECURSOS)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RecursoApi::class.java)
    }

    val profesionales: ProfesionalesApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_PROFESIONALES)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProfesionalesApi::class.java)
    }

    val frases: FrasesEstoicasApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_FRASES)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FrasesEstoicasApi::class.java)
    }
}
