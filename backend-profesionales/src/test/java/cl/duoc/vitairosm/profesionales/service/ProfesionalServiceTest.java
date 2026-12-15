package cl.duoc.vitairosm.profesionales.service;

import cl.duoc.vitairosm.profesionales.api.ProfesionalRequest;
import cl.duoc.vitairosm.profesionales.data.ProfesionalRepository;
import cl.duoc.vitairosm.profesionales.model.Profesional;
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
class ProfesionalServiceTest {
    @Mock ProfesionalRepository repository;
    @InjectMocks ProfesionalService service;

    @Test void listaYObtieneProfesionales() {
        Profesional profesional = new Profesional("Ana", "Orientación", List.of("10:00"));
        when(repository.findAll()).thenReturn(List.of(profesional));
        when(repository.findById(1L)).thenReturn(Optional.of(profesional));

        assertEquals("Ana", service.listar().getFirst().nombre());
        assertEquals(List.of("10:00"), service.obtener(1L).horarios());
    }

    @Test void creaYActualizaProfesionales() {
        when(repository.save(any(Profesional.class))).thenAnswer(call -> call.getArgument(0));
        ProfesionalRequest request = new ProfesionalRequest(" Ana ", " Orientación ", List.of("10:00", "11:30"));
        var creado = service.crear(request);
        assertEquals("Ana", creado.nombre());
        assertEquals("Orientación", creado.especialidad());

        Profesional existente = new Profesional("Antes", "Antes", List.of("09:00"));
        when(repository.findById(2L)).thenReturn(Optional.of(existente));
        var actualizado = service.actualizar(2L, request);
        assertEquals("Ana", actualizado.nombre());
        assertEquals(List.of("10:00", "11:30"), actualizado.horarios());
    }

    @Test void eliminaYDevuelve404CuandoNoExiste() {
        Profesional existente = new Profesional("Ana", "Orientación", List.of("10:00"));
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        service.eliminar(1L);
        verify(repository).delete(existente);

        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.obtener(9L));
        assertThrows(ResponseStatusException.class, () -> service.actualizar(9L,
                new ProfesionalRequest("A", "B", List.of("10:00"))));
        assertThrows(ResponseStatusException.class, () -> service.eliminar(9L));
    }
}
