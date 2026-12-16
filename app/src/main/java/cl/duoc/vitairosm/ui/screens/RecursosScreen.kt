package cl.duoc.vitairosm.ui.screens

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import cl.duoc.vitairosm.model.remote.FraseEstoica
import cl.duoc.vitairosm.model.remote.RecursoRemoto
import cl.duoc.vitairosm.model.remote.RecursoRequest
import cl.duoc.vitairosm.viewmodel.RecursosViewModel

private data class BorradorRecurso(
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: String = "Bienestar",
    val emoji: String = "🌿",
    val duracion: String = "5 minutos",
    val pasos: String = "Haz una pausa breve.\nElige un paso pequeño que te ayude hoy."
) {
    companion object {
        fun desde(recurso: RecursoRemoto) = BorradorRecurso(
            titulo = recurso.titulo,
            descripcion = recurso.descripcion,
            categoria = recurso.categoria,
            emoji = recurso.emoji,
            duracion = recurso.duracion,
            pasos = recurso.pasos.joinToString("\n")
        )
    }

    fun aRequest() = RecursoRequest(
        titulo = titulo.trim(),
        descripcion = descripcion.trim(),
        categoria = categoria.trim(),
        emoji = emoji.trim(),
        duracion = duracion.trim(),
        pasos = pasos.lines().map(String::trim).filter(String::isNotEmpty)
    )
}

private data class RecursoBiblioteca(
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val emoji: String,
    val duracion: String,
    val pasos: List<String>
)

private val recursosBiblioteca = listOf(
    RecursoBiblioteca(
        "Pausa para volver al presente",
        "Un ejercicio breve para hacer una pausa y notar lo que ocurre a tu alrededor.",
        "Bienestar", "🌿", "2 minutos",
        listOf("Apoya ambos pies en el suelo.", "Nombra cinco cosas que ves y tres sonidos que escuchas.", "Estira suavemente los hombros y pregúntate qué necesitas ahora.")
    ),
    RecursoBiblioteca(
        "Respiración a tu ritmo",
        "Prueba una pausa respiratoria cómoda, sin forzar el aire ni aguantarlo.",
        "Ansiedad", "🌬️", "1 minuto",
        listOf("Busca una postura cómoda.", "Inhala con suavidad y deja que la exhalación sea un poco más larga.", "Repite unas veces; si te incomoda, vuelve a respirar con normalidad.")
    ),
    RecursoBiblioteca(
        "Una rutina amable para descansar",
        "Pequeños hábitos pueden ayudarte a preparar un momento más tranquilo antes de dormir.",
        "Descanso", "🌙", "10 minutos",
        listOf("Baja la intensidad de las luces.", "Deja preparada una cosa para mañana.", "Elige una actividad tranquila, como leer o escuchar música suave.")
    ),
    RecursoBiblioteca(
        "Descarga mental en tres líneas",
        "Escribe sin buscar una respuesta perfecta: a veces ordenar las ideas ayuda a empezar.",
        "Emocional", "📝", "3 minutos",
        listOf("¿Qué estoy sintiendo ahora?", "¿Qué pudo influir en cómo me siento?", "¿Qué gesto pequeño podría ayudarme hoy?")
    ),
    RecursoBiblioteca(
        "Estudia en pasos pequeños",
        "Convierte una tarea grande en una acción concreta que puedas comenzar hoy.",
        "Estudios", "📚", "25 minutos",
        listOf("Anota lo pendiente y elige una sola tarea.", "Define el primer paso, por ejemplo abrir el documento y escribir un título.", "Avanza un bloque breve y luego toma una pausa.")
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecursosScreen(
    viewModel: RecursosViewModel,
    onVolver: () -> Unit,
    puedeAdministrarCatalogo: Boolean = false
) {
    val context = LocalContext.current
    val requierePermisoRedLocal = Build.VERSION.SDK_INT >= 37
    var permisoRedLocal by remember {
        mutableStateOf(
            !requierePermisoRedLocal || ContextCompat.checkSelfPermission(
                context, "android.permission.ACCESS_LOCAL_NETWORK"
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permisoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        permisoRedLocal = concedido
        if (concedido) viewModel.cargarRecursos()
    }

    LaunchedEffect(Unit) {
        if (permisoRedLocal) viewModel.cargarRecursos()
    }

    var busqueda by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf("Todas") }
    var recursoExpandido by remember { mutableStateOf<Long?>(null) }
    var recursoLocalExpandido by remember { mutableStateOf<String?>(null) }
    var recursoEditando by remember { mutableStateOf<RecursoRemoto?>(null) }
    var mostrarEditor by remember { mutableStateOf(false) }
    var borrador by remember { mutableStateOf(BorradorRecurso()) }
    var recursoPorEliminar by remember { mutableStateOf<RecursoRemoto?>(null) }

    val categorias = listOf("Todas") + recursosBiblioteca.map { it.categoria }.distinct()
    val recursosLocalesFiltrados = recursosBiblioteca.filter { recurso ->
        (categoriaSeleccionada == "Todas" || recurso.categoria == categoriaSeleccionada) &&
            (busqueda.isBlank() || "${recurso.titulo} ${recurso.descripcion} ${recurso.categoria}"
                .contains(busqueda.trim(), ignoreCase = true))
    }
    val recursosRemotosFiltrados = viewModel.recursos.filter { recurso ->
        busqueda.isBlank() || "${recurso.titulo} ${recurso.descripcion} ${recurso.categoria}"
            .contains(busqueda.trim(), ignoreCase = true)
    }

    if (mostrarEditor) {
        AlertDialog(
            onDismissRequest = { if (!viewModel.guardando) mostrarEditor = false },
            title = { Text(if (recursoEditando == null) "Nuevo recurso" else "Editar recurso") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 470.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    OutlinedTextField(
                        borrador.titulo,
                        { borrador = borrador.copy(titulo = it) },
                        label = { Text("Título") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                    )
                    OutlinedTextField(
                        borrador.descripcion,
                        { borrador = borrador.copy(descripcion = it) },
                        label = { Text("Descripción") },
                        minLines = 2
                    )
                    OutlinedTextField(
                        borrador.categoria,
                        { borrador = borrador.copy(categoria = it) },
                        label = { Text("Categoría") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        borrador.emoji,
                        { borrador = borrador.copy(emoji = it) },
                        label = { Text("Emoji") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        borrador.duracion,
                        { borrador = borrador.copy(duracion = it) },
                        label = { Text("Duración") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        borrador.pasos,
                        { borrador = borrador.copy(pasos = it) },
                        label = { Text("Pasos, uno por línea") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !viewModel.guardando && borrador.titulo.isNotBlank() &&
                        borrador.descripcion.isNotBlank() && borrador.pasos.lines().any(String::isNotBlank),
                    onClick = {
                        val request = borrador.aRequest()
                        val editando = recursoEditando
                        if (editando == null) viewModel.crearRecurso(request)
                        else viewModel.actualizarRecurso(editando.id, request)
                        mostrarEditor = false
                    }
                ) { Text(if (viewModel.guardando) "Guardando…" else "Guardar") }
            },
            dismissButton = {
                TextButton(enabled = !viewModel.guardando, onClick = { mostrarEditor = false }) { Text("Cancelar") }
            }
        )
    }

    recursoPorEliminar?.let { recurso ->
        AlertDialog(
            onDismissRequest = { recursoPorEliminar = null },
            title = { Text("Eliminar recurso") },
            text = { Text("¿Quieres eliminar «${recurso.titulo}» del catálogo remoto?") },
            confirmButton = {
                TextButton(
                    enabled = !viewModel.guardando,
                    onClick = {
                        viewModel.eliminarRecurso(recurso.id)
                        recursoPorEliminar = null
                    }
                ) { Text("Eliminar", color = Color(0xFFB3261E)) }
            },
            dismissButton = { TextButton(onClick = { recursoPorEliminar = null }) { Text("Cancelar") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF2F8FB)).safeDrawingPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Tu bienestar, paso a paso", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF000E2E))
                Text("Biblioteca de recursos", fontSize = 14.sp, color = Color(0xFF536477))
            }
            TextButton(onClick = onVolver) { Text("Volver", color = Color(0xFF007F9E)) }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FraseEstoicaCard(
                    frase = viewModel.frase,
                    error = viewModel.errorFrase,
                    onActualizar = viewModel::cargarFrase
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Recursos para ti", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF000E2E))
                    Text("Ideas prácticas para acompañarte a tu ritmo.", fontSize = 13.sp, color = Color(0xFF536477))
                }
            }

            item {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Buscar un recurso") },
                    leadingIcon = { Text("⌕", fontSize = 24.sp, color = Color(0xFF007F9E)) },
                    shape = RoundedCornerShape(16.dp)
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categorias) { categoria ->
                        FilterChip(
                            selected = categoriaSeleccionada == categoria,
                            onClick = { categoriaSeleccionada = categoria },
                            label = { Text(categoria) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF007F9E),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            item {
                Text("${recursosLocalesFiltrados.size} recursos disponibles", fontSize = 12.sp, color = Color(0xFF536477))
            }

            items(recursosLocalesFiltrados, key = { it.titulo }) { recurso ->
                val abierto = recursoLocalExpandido == recurso.titulo
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE1ECF2))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFEAF5F5), modifier = Modifier.size(48.dp)) {
                                Box(contentAlignment = Alignment.Center) { Text(recurso.emoji, fontSize = 24.sp) }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(recurso.titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF000E2E))
                                Text("${recurso.categoria}  ·  ${recurso.duracion}", fontSize = 12.sp, color = Color(0xFF007F9E), fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Text(recurso.descripcion, fontSize = 14.sp, lineHeight = 20.sp, color = Color(0xFF536477))
                        if (abierto) {
                            HorizontalDivider(color = Color(0xFFE1ECF2))
                            recurso.pasos.forEachIndexed { index, paso ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                                    Surface(shape = CircleShape, color = Color(0xFFE5F4F5), modifier = Modifier.size(24.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("${index + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF007F9E))
                                        }
                                    }
                                    Text(paso, modifier = Modifier.weight(1f), fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF263B4D))
                                }
                            }
                        }
                        TextButton(onClick = { recursoLocalExpandido = if (abierto) null else recurso.titulo }) {
                            Text(if (abierto) "Cerrar pasos ↑" else "Ver pasos →", fontWeight = FontWeight.Bold)
                        }
                        viewModel.errorRecursos?.let { Text(it, color = Color(0xFFB3261E), fontSize = 13.sp) }
                        viewModel.mensaje?.let { Text(it, color = Color(0xFF167A63), fontSize = 13.sp) }
                    }
                }
            }

            item {
                Text("Más ideas", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF000E2E))
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE1ECF2))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (requierePermisoRedLocal && !permisoRedLocal) {
                            Text("Permite la conexión local para cargar más recursos.", fontSize = 13.sp, color = Color(0xFF536477))
                            Button(onClick = { permisoLauncher.launch("android.permission.ACCESS_LOCAL_NETWORK") }) {
                                Text("Conectar")
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = viewModel::cargarRecursos, enabled = !viewModel.cargandoRecursos) {
                                    Text(if (viewModel.cargandoRecursos) "Cargando…" else "Actualizar")
                                }
                                if (puedeAdministrarCatalogo) {
                                    OutlinedButton(
                                        enabled = permisoRedLocal && !viewModel.guardando,
                                        onClick = {
                                            recursoEditando = null
                                            borrador = BorradorRecurso()
                                            mostrarEditor = true
                                        }
                                    ) { Text("Agregar") }
                                }
                            }
                        }
                        viewModel.errorRecursos?.let { Text(it, color = Color(0xFFB3261E), fontSize = 13.sp) }
                        viewModel.mensaje?.let { Text(it, color = Color(0xFF167A63), fontSize = 13.sp) }
                    }
                }
            }

            items(recursosRemotosFiltrados, key = { "remote-${it.id}" }) { recurso ->
                val abierto = recursoExpandido == recurso.id
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE1ECF2))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFEAF5F5), modifier = Modifier.size(48.dp)) {
                                Box(contentAlignment = Alignment.Center) { Text(recurso.emoji, fontSize = 24.sp) }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(recurso.titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF000E2E))
                                Text("${recurso.categoria}  ·  ${recurso.duracion}", fontSize = 12.sp, color = Color(0xFF007F9E), fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Text(recurso.descripcion, fontSize = 14.sp, lineHeight = 20.sp, color = Color(0xFF536477))
                        if (abierto) {
                            HorizontalDivider(color = Color(0xFFE1ECF2))
                            recurso.pasos.forEachIndexed { index, paso ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                                    Surface(shape = CircleShape, color = Color(0xFFE5F4F5), modifier = Modifier.size(24.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("${index + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF007F9E))
                                        }
                                    }
                                    Text(paso, modifier = Modifier.weight(1f), fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF263B4D))
                                }
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.Center) {
                            TextButton(onClick = { recursoExpandido = if (abierto) null else recurso.id }) {
                                Text(if (abierto) "Cerrar pasos ↑" else "Ver pasos →", fontWeight = FontWeight.Bold)
                            }
                            if (puedeAdministrarCatalogo) {
                                TextButton(
                                    enabled = !viewModel.guardando,
                                    onClick = {
                                        recursoEditando = recurso
                                        borrador = BorradorRecurso.desde(recurso)
                                        mostrarEditor = true
                                    }
                                ) { Text("Editar") }
                                TextButton(
                                    enabled = !viewModel.guardando,
                                    onClick = { recursoPorEliminar = recurso }
                                ) { Text("Eliminar", color = Color(0xFFB3261E)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FraseEstoicaCard(frase: FraseEstoica?, error: String?, onActualizar: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE5F4F5)),
        border = BorderStroke(1.dp, Color(0xFFD1E9E9))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Una frase para reflexionar", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF005B70))
            if (frase != null) {
                Text("“${frase.texto}”", fontSize = 15.sp, lineHeight = 21.sp, color = Color(0xFF234252))
                val referencia = listOfNotNull(frase.autor, frase.obra).joinToString(" · ")
                Text("— $referencia", fontSize = 12.sp, color = Color(0xFF536477))
            } else {
                Text(error ?: "Cargando frase…", fontSize = 13.sp, color = Color(0xFF536477))
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Fuente: Frases Estoicas", modifier = Modifier.weight(1f), fontSize = 11.sp, color = Color(0xFF536477))
                TextButton(onClick = onActualizar) { Text("Ver otra") }
            }
        }
    }
}
