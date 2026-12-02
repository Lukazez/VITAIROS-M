package cl.duoc.vitairosm.recursos.config;

import cl.duoc.vitairosm.recursos.data.RecursoRepository;
import cl.duoc.vitairosm.recursos.model.Recurso;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DatosIniciales {
    @Bean
    CommandLineRunner cargarRecursosDemo(RecursoRepository repository) {
        return args -> {
            if (repository.count() > 0) return;
            repository.saveAll(List.of(
                    new Recurso("Mapa de personas de confianza", "Identifica con quién podrías conversar si necesitas compañía o apoyo.", "Relaciones", "🤝", "5 minutos", List.of("Anota dos personas con quienes te sientas en confianza.", "Piensa cómo podrías contactarlas.", "Elige una y envíale un saludo cuando te sientas preparado.")),
                    new Recurso("Ordena una tarea pendiente", "Un plan pequeño puede hacer que una tarea parezca más manejable.", "Estudios", "🗂️", "10 minutos", List.of("Escribe qué necesitas terminar.", "Divide la tarea en tres acciones breves.", "Elige una acción para comenzar hoy.")),
                    new Recurso("Prepara una conversación importante", "Tomarte un momento para ordenar tus ideas puede facilitar una conversación.", "Relaciones", "💬", "5 minutos", List.of("Piensa qué quieres comunicar.", "Escribe cómo te sientes usando frases en primera persona.", "Busca un momento tranquilo para conversar.")),
                    new Recurso("Pausa para hidratarte", "Un recordatorio amable para atender una necesidad básica durante el día.", "Bienestar", "💧", "2 minutos", List.of("Deja lo que estás haciendo por un momento.", "Toma un vaso de agua si te apetece.", "Nota cómo te sientes antes de retomar tu actividad.")),
                    new Recurso("Reconoce un logro pequeño", "Darte cuenta de lo que sí pudiste hacer también forma parte del progreso.", "Emocional", "🌱", "3 minutos", List.of("Recuerda algo que hayas resuelto o intentado hoy.", "Reconoce el esfuerzo que te tomó.", "Piensa qué te gustaría intentar después."))
            ));
        };
    }
}
