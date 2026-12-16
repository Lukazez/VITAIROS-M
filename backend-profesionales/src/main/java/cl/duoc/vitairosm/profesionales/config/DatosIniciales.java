package cl.duoc.vitairosm.profesionales.config;

import cl.duoc.vitairosm.profesionales.data.ProfesionalRepository;
import cl.duoc.vitairosm.profesionales.model.Profesional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DatosIniciales {
    @Bean
    CommandLineRunner cargarProfesionalesDemo(ProfesionalRepository repository) {
        return args -> {
            if (repository.count() > 0) return;
            repository.saveAll(List.of(
                    new Profesional("Dra. Maria Gomez", "Psicologia Clinica", List.of("09:30", "10:00", "11:30", "15:00")),
                    new Profesional("Lic. Carlos Perez", "Orientación Emocional", List.of("10:00", "14:00", "15:00", "16:30")),
                    new Profesional("Dra. Ana Fernandez", "Bienestar y Mindfulness", List.of("09:00", "11:00", "12:30", "17:00"))
            ));
        };
    }
}
