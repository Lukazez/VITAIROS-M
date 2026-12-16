package cl.duoc.vitairosm.recursos.service;

import cl.duoc.vitairosm.recursos.api.RecursoRequest;
import cl.duoc.vitairosm.recursos.data.RecursoRepository;
import cl.duoc.vitairosm.recursos.model.Recurso;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecursoServiceTest {
    @Mock RecursoRepository repository;
    @InjectMocks RecursoService service;

    @Test void listaYObtieneRecursos() {
        Recurso recurso = new Recurso("Pausa", "Respira", "Bienestar", "🌿", "2 minutos", List.of("Inhala"));
        when(repository.findAll()).thenReturn(List.of(recurso));
        when(repository.findById(1L)).thenReturn(Optional.of(recurso));

        assertEquals("Pausa", service.listar().getFirst().titulo());
        assertEquals("Respira", service.obtener(1L).descripcion());
    }

    @Test void creaYActualizaConCamposRecortados() {
        when(repository.save(any(Recurso.class))).thenAnswer(call -> call.getArgument(0));
        RecursoRequest nuevo = new RecursoRequest(" Pausa ", " Respira ", " Bienestar ", " 🌿 ", " 2 minutos ", List.of(" Inhala "));

        var creado = service.crear(nuevo);
        assertEquals("Pausa", creado.titulo());
        assertEquals("Bienestar", creado.categoria());
        assertEquals(List.of(" Inhala "), creado.pasos());

        Recurso existente = new Recurso("Antes", "Antes", "Bienestar", "🌿", "1 minuto", List.of("Antes"));
        when(repository.findById(3L)).thenReturn(Optional.of(existente));
        var actualizado = service.actualizar(3L, nuevo);
        assertEquals("Pausa", actualizado.titulo());
        assertEquals("Respira", actualizado.descripcion());
    }

    @Test void eliminaYDevuelve404CuandoNoExiste() {
        Recurso existente = new Recurso("Pausa", "Respira", "Bienestar", "🌿", "2 minutos", List.of("Inhala"));
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        service.eliminar(1L);
        verify(repository).delete(existente);

        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.obtener(9L));
        assertThrows(ResponseStatusException.class, () -> service.actualizar(9L,
                new RecursoRequest("A", "B", "C", "D", "E", List.of("F"))));
        assertThrows(ResponseStatusException.class, () -> service.eliminar(9L));
    }
}
