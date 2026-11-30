package cl.duoc.vitairosm.model.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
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
    // Emulador Android -> equipo anfitrión. En un teléfono físico, sustituir por la IP LAN del PC.
    private const val URL_MICROSERVICIO = "http://10.0.2.2:8080/"
    private const val URL_FRASES = "https://frasesestoicas.com/api/v1/"

    val recursos: RecursoApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_MICROSERVICIO)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RecursoApi::class.java)
    }

    val frases: FrasesEstoicasApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_FRASES)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FrasesEstoicasApi::class.java)
    }
}
