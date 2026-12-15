package cl.duoc.vitairosm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duoc.vitairosm.model.CitaEntity
import cl.duoc.vitairosm.model.remote.Profesional
import cl.duoc.vitairosm.model.remote.ProfesionalRequest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfesionalesScreen(
    onVolver: () -> Unit,
    listaProfesionales: List<Profesional>,
    cargandoProfesionales: Boolean,
    errorProfesionales: String?,
    onActualizarProfesionales: () -> Unit,
    onActualizarCitas: () -> Unit = {},
    errorCitas: String? = null,
    mensajeCitas: String? = null,
    cargandoCitas: Boolean = false,
    guardandoCita: Boolean = false,
    citasGuardadas: List<CitaEntity> = emptyList(),
    onAgendarCita: (CitaEntity) -> Unit = {},
    onCancelarCita: (CitaEntity) -> Unit = {},
    puedeAdministrarProfesionales: Boolean = false,
    puedeAgendarCitas: Boolean = true,
    puedeGestionarCitas: Boolean = false,
    guardandoCatalogo: Boolean = false,
    onGuardarProfesional: (Long?, ProfesionalRequest) -> Unit = { _, _ -> },
    onEliminarProfesional: (Long) -> Unit = {}
) {
    val formatoFecha = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale("es", "CL")).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    var profesionalSeleccionado by remember(listaProfesionales) { mutableStateOf(listaProfesionales.first()) }
    var mostrarCalendario by remember { mutableStateOf(false) }
    var fechaSeleccionada by remember {
        mutableStateOf(
            SimpleDateFormat("dd/MM/yyyy", Locale("es", "CL")).format(Date())
        )
    }
    var horaSeleccionada by remember { mutableStateOf<String?>(null) }
    var situacion by remember { mutableStateOf("") }
    var errorValidacion by remember { mutableStateOf<String?>(null) }
    var mostrarEditorProfesional by remember { mutableStateOf(false) }
    var profesionalEditando by remember { mutableStateOf<Profesional?>(null) }
    var nombreBorrador by remember { mutableStateOf("") }
    var especialidadBorrador by remember { mutableStateOf("") }
    var horariosBorrador by remember { mutableStateOf("") }
    var errorBorrador by remember { mutableStateOf<String?>(null) }
    var profesionalPorEliminar by remember { mutableStateOf<Profesional?>(null) }

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val inicioHoyUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                return utcTimeMillis >= inicioHoyUtc
            }
        }
    )

    val horasOcupadas = remember(citasGuardadas, profesionalSeleccionado, fechaSeleccionada) {
        citasGuardadas
            .filter {
                it.profesional == profesionalSeleccionado.nombre &&
                        it.fecha == fechaSeleccionada
            }
            .map { it.hora }
            .toSet()
    }

    if (mostrarCalendario) {
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            fechaSeleccionada = formatoFecha.format(Date(millis))
                            horaSeleccionada = null
                        }
                        mostrarCalendario = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (mostrarEditorProfesional) {
        AlertDialog(
            onDismissRequest = { if (!guardandoCatalogo) mostrarEditorProfesional = false },
            title = { Text(if (profesionalEditando == null) "Agregar profesional" else "Editar profesional") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(nombreBorrador, { nombreBorrador = it }, label = { Text("Nombre") }, singleLine = true)
                    OutlinedTextField(especialidadBorrador, { especialidadBorrador = it }, label = { Text("Especialidad") }, singleLine = true)
                    OutlinedTextField(
                        horariosBorrador,
                        { horariosBorrador = it },
                        label = { Text("Horarios (09:00, 10:30)") },
                        supportingText = { Text("Usa formato de 24 horas y separa cada horario con coma.") },
                        minLines = 2
                    )
                    errorBorrador?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(enabled = !guardandoCatalogo, onClick = {
                    val horas = horariosBorrador.split(",").map(String::trim).filter(String::isNotEmpty)
                    val formatoHora = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
                    errorBorrador = when {
                        nombreBorrador.isBlank() -> "Escribe el nombre del profesional."
                        especialidadBorrador.isBlank() -> "Escribe su especialidad."
                        horas.isEmpty() || horas.any { !formatoHora.matches(it) } -> "Revisa los horarios; deben tener formato HH:mm."
                        horas.distinct().size != horas.size -> "No repitas horarios."
                        else -> null
                    }
                    if (errorBorrador == null) {
                        onGuardarProfesional(profesionalEditando?.id, ProfesionalRequest(nombreBorrador.trim(), especialidadBorrador.trim(), horas))
                        mostrarEditorProfesional = false
                    }
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(enabled = !guardandoCatalogo, onClick = { mostrarEditorProfesional = false }) { Text("Cancelar") }
            }
        )
    }

    profesionalPorEliminar?.let { profesional ->
        AlertDialog(
            onDismissRequest = { profesionalPorEliminar = null },
            title = { Text("Eliminar profesional") },
            text = { Text("¿Quieres quitar a ${profesional.nombre} del catálogo?") },
            confirmButton = {
                TextButton(enabled = !guardandoCatalogo, onClick = {
                    onEliminarProfesional(profesional.id)
                    profesionalPorEliminar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { profesionalPorEliminar = null }) { Text("Cancelar") } }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F8FB))
            .safeDrawingPadding()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profesionales",
                        fontSize = 24.sp,
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF000E2E)
                    )
                    TextButton(onClick = onVolver) {
                        Text("Volver")
                    }
                }
            }

            if (cargandoProfesionales || errorProfesionales != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (cargandoProfesionales) {
                                LinearProgressIndicator(Modifier.fillMaxWidth())
                                Text("Actualizando catálogo de profesionales…", color = Color(0xFF536477))
                            }
                            errorProfesionales?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            if (errorProfesionales != null) {
                                OutlinedButton(onClick = onActualizarProfesionales) { Text("Reintentar conexión") }
                            }
                        }
                    }
                }
            }

            if (puedeAdministrarProfesionales) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Administrar catálogo", fontWeight = FontWeight.Bold, color = Color(0xFF000E2E))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(enabled = !guardandoCatalogo, onClick = {
                                    profesionalEditando = null
                                    nombreBorrador = ""
                                    especialidadBorrador = ""
                                    horariosBorrador = ""
                                    errorBorrador = null
                                    mostrarEditorProfesional = true
                                }) { Text("Agregar") }
                                OutlinedButton(enabled = !cargandoProfesionales, onClick = onActualizarProfesionales) { Text("Actualizar") }
                            }
                            listaProfesionales.forEach { profesional ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(profesional.nombre, modifier = Modifier.weight(1f))
                                    TextButton(enabled = !guardandoCatalogo, onClick = {
                                        profesionalEditando = profesional
                                        nombreBorrador = profesional.nombre
                                        especialidadBorrador = profesional.especialidad
                                        horariosBorrador = profesional.horarios.joinToString(", ")
                                        errorBorrador = null
                                        mostrarEditorProfesional = true
                                    }) { Text("Editar") }
                                    TextButton(enabled = !guardandoCatalogo, onClick = { profesionalPorEliminar = profesional }) {
                                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (errorCitas != null || mensajeCitas != null) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            errorCitas?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            mensajeCitas?.let { Text(it, color = Color(0xFF167A63)) }
                        }
                    }
                }
            }

            if (puedeAgendarCitas) item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "1. Selecciona un profesional",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF000E2E)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listaProfesionales.forEach { prof ->
                                FilterChip(
                                    selected = profesionalSeleccionado == prof,
                                    onClick = {
                                        profesionalSeleccionado = prof
                                        horaSeleccionada = null
                                    },
                                    label = { Text(prof.nombre) }
                                )
                            }
                        }

                        Text(
                            text = "Especialidad: ${profesionalSeleccionado.especialidad}",
                            fontSize = 13.sp,
                            color = Color(0xFF007F9E),
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "2. Elige una fecha en el calendario",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF000E2E)
                        )
                        OutlinedButton(
                            onClick = { mostrarCalendario = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Fecha: $fechaSeleccionada")
                        }

                        Text(
                            text = "3. Horarios disponibles",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF000E2E)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            profesionalSeleccionado.horarios.forEach { hora ->
                                val ocupada = hora in horasOcupadas
                                FilterChip(
                                    selected = horaSeleccionada == hora,
                                    enabled = !ocupada,
                                    onClick = { horaSeleccionada = hora },
                                    label = {
                                        Text(if (ocupada) "$hora · Tomada" else "$hora hrs")
                                    }
                                )
                            }
                        }

                        Text(
                            text = "4. Explica tu situación",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF000E2E)
                        )
                        OutlinedTextField(
                            value = situacion,
                            onValueChange = { if (it.length <= 300) situacion = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            placeholder = {
                                Text("Describe brevemente qué te pasa o en qué necesitas apoyo...")
                            },
                            supportingText = { Text("${situacion.length}/300") },
                            shape = RoundedCornerShape(10.dp)
                        )

                        if (errorValidacion != null) {
                            Text(
                                text = errorValidacion!!,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            enabled = !guardandoCita,
                            onClick = {
                                when {
                                    horaSeleccionada == null -> {
                                        errorValidacion = "Selecciona una hora disponible."
                                    }
                                    situacion.trim().length < 8 -> {
                                        errorValidacion = "Escribe brevemente tu situación (al menos 8 caracteres)."
                                    }
                                    else -> {
                                        errorValidacion = null
                                        onAgendarCita(
                                            CitaEntity(
                                                profesional = profesionalSeleccionado.nombre,
                                                especialidad = profesionalSeleccionado.especialidad,
                                                fecha = fechaSeleccionada,
                                                hora = horaSeleccionada!!,
                                                motivo = situacion.trim(),
                                                profesionalId = profesionalSeleccionado.id
                                            )
                                        )
                                        horaSeleccionada = null
                                        situacion = ""
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (guardandoCita) "Guardando cita…" else "Confirmar hora")
                        }
                    }
                }
            }

            if (puedeAgendarCitas || puedeGestionarCitas) item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (puedeGestionarCitas) "Agenda de citas (${citasGuardadas.size})" else "Mis horas agendadas (${citasGuardadas.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF000E2E),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onActualizarCitas, enabled = !cargandoCitas) {
                        Text(if (cargandoCitas) "Cargando…" else "Actualizar citas")
                    }
                }
            }

            if ((puedeAgendarCitas || puedeGestionarCitas) && citasGuardadas.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text(
                            text = if (puedeGestionarCitas) "Todavía no hay citas agendadas en este dispositivo."
                            else "Todavía no tienes horas agendadas.",
                            modifier = Modifier.padding(16.dp),
                            fontSize = 14.sp,
                            color = Color(0xFF536477)
                        )
                    }
                }
            } else if (puedeAgendarCitas || puedeGestionarCitas) {
                items(citasGuardadas, key = { it.id }) { cita ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cita.profesional,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF000E2E)
                                    )
                                    Text(
                                        text = cita.especialidad,
                                        fontSize = 13.sp,
                                        color = Color(0xFF007F9E),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                TextButton(enabled = !guardandoCita, onClick = { onCancelarCita(cita) }) {
                                    Text(if (puedeGestionarCitas) "Quitar cita" else "Cancelar", color = MaterialTheme.colorScheme.error)
                                }
                            }

                            Text(
                                text = "Fecha y hora: ${cita.fecha} · ${cita.hora} hrs",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF000E2E)
                            )

                            if (puedeGestionarCitas && cita.usuarioCorreo.isNotBlank()) {
                                Text("Solicitada por: ${cita.usuarioNombre} · ${cita.usuarioCorreo}", color = Color(0xFF536477), fontSize = 13.sp)
                            }

                            Text(
                                text = "Situación: ${cita.motivo}",
                                fontSize = 13.sp,
                                color = Color(0xFF536477)
                            )
                        }
                    }
                }
            }
        }

    }
}
