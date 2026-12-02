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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class Profesional(
    val nombre: String,
    val especialidad: String,
    val horarios: List<String>
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfesionalesScreen(
    onVolver: () -> Unit,
    citasGuardadas: List<CitaEntity> = emptyList(),
    onAgendarCita: (CitaEntity) -> Unit = {},
    onCancelarCita: (CitaEntity) -> Unit = {}
) {
    val listaProfesionales = listOf(
        Profesional("Dra. Maria Gomez", "Psicologia Clinica", listOf("09:30", "10:00", "11:30", "15:00")),
        Profesional("Lic. Carlos Perez", "Orientación Emocional", listOf("10:00", "14:00", "15:00", "16:30")),
        Profesional("Dra. Ana Fernandez", "Bienestar y Mindfulness", listOf("09:00", "11:00", "12:30", "17:00"))
    )

    val formatoFecha = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale("es", "CL")).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    var profesionalSeleccionado by remember { mutableStateOf(listaProfesionales.first()) }
    var mostrarCalendario by remember { mutableStateOf(false) }
    var fechaSeleccionada by remember {
        mutableStateOf(
            SimpleDateFormat("dd/MM/yyyy", Locale("es", "CL")).format(Date())
        )
    }
    var horaSeleccionada by remember { mutableStateOf<String?>(null) }
    var situacion by remember { mutableStateOf("") }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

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

            item {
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
                                                motivo = situacion.trim()
                                            )
                                        )
                                        horaSeleccionada = null
                                        situacion = ""
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Confirmar hora")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Horas agendadas (${citasGuardadas.size})",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF000E2E)
                )
            }

            if (citasGuardadas.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text(
                            text = "Todavía no tienes horas agendadas.",
                            modifier = Modifier.padding(16.dp),
                            fontSize = 14.sp,
                            color = Color(0xFF536477)
                        )
                    }
                }
            } else {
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
                                TextButton(onClick = { onCancelarCita(cita) }) {
                                    Text("Cancelar", color = MaterialTheme.colorScheme.error)
                                }
                            }

                            Text(
                                text = "Fecha y hora: ${cita.fecha} · ${cita.hora} hrs",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF000E2E)
                            )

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