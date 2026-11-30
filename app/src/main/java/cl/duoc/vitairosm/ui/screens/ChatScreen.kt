package cl.duoc.vitairosm.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MensajeChat(val texto: String, val esUsuario: Boolean)

private data class ConsultaRapida(val titulo: String, val emoji: String, val pregunta: String)

@Composable
fun ChatScreen(onVolver: () -> Unit) {
    val mensajeInicial = MensajeChat(
        "Hola, soy el asistente de VITAIROS-M. Puedo compartir ideas generales para momentos de estrés, descanso o estudio. ¿Qué te gustaría conversar?",
        false
    )
    var mensajes by remember { mutableStateOf(listOf(mensajeInicial)) }
    val listState = rememberLazyListState()
    val consultas = listOf(
        ConsultaRapida("Estrés", "🌬️", "¿Qué puedo hacer cuando siento estrés?"),
        ConsultaRapida("Dormir mejor", "🌙", "Me cuesta dormir, ¿qué puedo probar?"),
        ConsultaRapida("Ánimo", "💛", "Hoy me siento triste"),
        ConsultaRapida("Estudios", "📚", "Me siento sobrepasado con los estudios")
    )

    fun enviar(pregunta: String) {
        val limpia = pregunta.trim()
        if (limpia.isEmpty()) return
        mensajes = mensajes + MensajeChat(limpia, true) + MensajeChat(obtenerRespuestaPredefinida(limpia), false)
    }

    LaunchedEffect(mensajes.size) {
        if (mensajes.isNotEmpty()) listState.animateScrollToItem(mensajes.lastIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F8FB))
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE5F4F5)),
            border = BorderStroke(1.dp, Color(0xFFD1E9E9))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("💬", fontSize = 24.sp) }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Chat de orientación", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF000E2E))
                    Text("Respuestas automáticas · orientación general", fontSize = 12.sp, color = Color(0xFF536477))
                }
                TextButton(onClick = onVolver) { Text("Volver", color = Color(0xFF007F9E)) }
            }
        }

        if (mensajes.size > 1) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { mensajes = listOf(mensajeInicial) }) { Text("Empezar de nuevo") }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mensajes) { mensaje ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (mensaje.esUsuario) Alignment.End else Alignment.Start
                ) {
                    Text(
                        text = if (mensaje.esUsuario) "Tú" else "VITAIROS-M",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF536477),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp, topEnd = 18.dp,
                            bottomStart = if (mensaje.esUsuario) 18.dp else 5.dp,
                            bottomEnd = if (mensaje.esUsuario) 5.dp else 18.dp
                        ),
                        color = if (mensaje.esUsuario) Color(0xFF005B70) else Color.White,
                        border = if (mensaje.esUsuario) null else BorderStroke(1.dp, Color(0xFFE1ECF2)),
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Text(
                            mensaje.texto,
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp),
                            color = if (mensaje.esUsuario) Color.White else Color(0xFF000E2E),
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )
                    }
                }
            }
        }

        Text("Elige una consulta", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF000E2E))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(consultas) { consulta ->
                AssistChip(
                    onClick = { enviar(consulta.pregunta) },
                    label = { Text("${consulta.emoji}  ${consulta.titulo}") },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Color.White,
                        labelColor = Color(0xFF005B70)
                    ),
                    border = BorderStroke(1.dp, Color(0xFFD6E5EC))
                )
            }
        }

        Text(
            "Este chat usa respuestas predefinidas y no reemplaza la atención de un profesional. Si estás en peligro inmediato, busca ayuda de emergencia local o contacta ahora a alguien de confianza.",
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = Color(0xFF536477)
        )
    }
}

fun obtenerRespuestaPredefinida(pregunta: String): String {
    val consulta = pregunta.lowercase()
    return when {
        listOf("suicid", "hacerme daño", "hacer daño", "no quiero vivir").any(consulta::contains) ->
            "Siento que estés pasando por algo tan difícil. Si hay peligro inmediato, contacta a los servicios de emergencia de tu zona y avisa ahora a una persona de confianza para que te acompañe. No tienes que manejar esto a solas."
        listOf("estrés", "estres", "ansiedad", "nervios").any(consulta::contains) ->
            "Puedes hacer una pausa breve: apoya los pies en el suelo, suelta los hombros y nombra lentamente cinco cosas que ves. Después, elige un paso pequeño que puedas hacer ahora."
        listOf("dormir", "sueño", "sueno", "descans").any(consulta::contains) ->
            "Prueba una rutina tranquila antes de acostarte: baja la luz, deja el teléfono a un lado unos minutos y mantén un horario parecido. Si esto te preocupa o persiste, coméntalo con un profesional de salud."
        listOf("triste", "ánimo", "animo", "solo", "sola").any(consulta::contains) ->
            "Gracias por contarlo. Puedes ponerle nombre a lo que sientes y escribir qué necesitas en este momento. Si te ayuda, habla con alguien de confianza; pedir compañía también es un buen primer paso."
        listOf("estudio", "tarea", "prueba", "examen").any(consulta::contains) ->
            "Cuando todo parece mucho, anota las tareas y elige una que puedas avanzar en 10 minutos. Haz una pausa corta al terminar y vuelve a priorizar. No tienes que resolverlo todo de una vez."
        else ->
            "Gracias por compartirlo. ¿Te ayudaría más ordenar lo que pasó, pensar en un paso pequeño para ahora o buscar a alguien con quien hablar? Estas ideas son generales; un profesional puede acompañarte de forma personalizada."
    }
}
