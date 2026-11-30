package cl.duoc.vitairosm.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairosm.model.remote.ClientesRetrofit
import cl.duoc.vitairosm.model.remote.FraseEstoica
import cl.duoc.vitairosm.model.remote.FrasesEstoicasApi
import cl.duoc.vitairosm.model.remote.RecursoApi
import cl.duoc.vitairosm.model.remote.RecursoRemoto
import cl.duoc.vitairosm.model.remote.RecursoRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.io.IOException

class   RecursosViewModel(
    private val recursoApi: RecursoApi = ClientesRetrofit.recursos,
    private val fraseApi: FrasesEstoicasApi = ClientesRetrofit.frases
) : ViewModel() {
    var recursos by mutableStateOf<List<RecursoRemoto>>(emptyList())
        private set
    var frase by mutableStateOf<FraseEstoica?>(null)
        private set
    private var frasesDisponibles: List<FraseEstoica> = emptyList()
    private var cargandoFrases = false
    var cargandoRecursos by mutableStateOf(false)
        private set
    var guardando by mutableStateOf(false)
        private set
    var errorRecursos by mutableStateOf<String?>(null)
        private set
    var errorFrase by mutableStateOf<String?>(null)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    init {
        cargarFrase()
    }

    fun cargarRecursos() {
        if (cargandoRecursos) return
        cargandoRecursos = true
        errorRecursos = null
        viewModelScope.launch {
            try {
                recursos = recursoApi.listar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorRecursos = mensajeDeRed(e)
            } finally {
                cargandoRecursos = false
            }
        }
    }

    fun cargarFrase() {
        if (frasesDisponibles.isNotEmpty()) {
            frase = elegirOtraFrase()
            errorFrase = null
            return
        }
        if (cargandoFrases) return
        cargandoFrases = true
        errorFrase = null
        viewModelScope.launch {
            try {
                val respuesta = fraseApi.obtenerCitas()
                frasesDisponibles = extraerFrases(respuesta)
                if (frasesDisponibles.isEmpty()) {
                    errorFrase = "No se encontraron frases disponibles. Intenta de nuevo."
                } else {
                    frase = frasesDisponibles.random()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                errorFrase = "No se pudieron cargar las frases. Revisa tu conexión e intenta de nuevo."
            } finally {
                cargandoFrases = false
            }
        }
    }

    private fun elegirOtraFrase(): FraseEstoica {
        val alternativas = frasesDisponibles.filter { it.texto != frase?.texto }
        return (alternativas.ifEmpty { frasesDisponibles }).random()
    }

    private fun extraerFrases(respuesta: JsonElement): List<FraseEstoica> {
        val lista = buscarArreglo(respuesta) ?: return emptyList()
        return lista.mapNotNull { item ->
            if (!item.isJsonObject) return@mapNotNull null
            val objeto = item.asJsonObject
            val texto = valor(objeto, "text", "quote", "frase") ?: return@mapNotNull null
            val autor = valor(objeto, "author", "autor")?.let(::nombreLegible) ?: "Autor desconocido"
            val obra = valor(objeto, "work", "obra")?.let(::nombreLegible)
            FraseEstoica(texto.trim(), autor, obra)
        }.filter { it.texto.isNotBlank() }
    }

    private fun buscarArreglo(elemento: JsonElement): List<JsonElement>? {
        if (elemento.isJsonArray) return elemento.asJsonArray.toList()
        if (!elemento.isJsonObject) return null
        val objeto: JsonObject = elemento.asJsonObject
        val clavesPreferidas = listOf("quotes", "data", "results", "items")
        clavesPreferidas.forEach { clave ->
            objeto.get(clave)?.let { buscarArreglo(it)?.let { lista -> return lista } }
        }
        objeto.entrySet().forEach { (_, valor) ->
            buscarArreglo(valor)?.let { return it }
        }
        return null
    }

    private fun valor(objeto: JsonObject, vararg claves: String): String? {
        claves.forEach { clave ->
            val campo = objeto.get(clave) ?: return@forEach
            if (campo.isJsonPrimitive && campo.asJsonPrimitive.isString) return campo.asString
        }
        return null
    }

    private fun nombreLegible(valor: String): String = valor
        .replace('-', ' ')
        .replace('_', ' ')
        .split(' ')
        .joinToString(" ") { palabra -> palabra.replaceFirstChar { it.uppercase() } }

    fun crearRecurso(request: RecursoRequest) = guardarOperacion("Recurso agregado.") {
        recursoApi.crear(request)
    }

    fun actualizarRecurso(id: Long, request: RecursoRequest) = guardarOperacion("Recurso actualizado.") {
        recursoApi.actualizar(id, request)
    }

    fun eliminarRecurso(id: Long) = guardarOperacion("Recurso eliminado.") {
        recursoApi.eliminar(id)
    }

    private fun guardarOperacion(exito: String, accion: suspend () -> Any) {
        if (guardando) return
        guardando = true
        mensaje = null
        errorRecursos = null
        viewModelScope.launch {
            try {
                accion()
                mensaje = exito
                recursos = recursoApi.listar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorRecursos = mensajeDeRed(e)
            } finally {
                guardando = false
            }
        }
    }

    private fun mensajeDeRed(error: Exception): String = when (error) {
        is IOException -> "No hay conexión con el servicio. Inícialo y revisa la dirección configurada."
        else -> "El servicio rechazó la solicitud. Revisa los datos e intenta de nuevo."
    }
}
