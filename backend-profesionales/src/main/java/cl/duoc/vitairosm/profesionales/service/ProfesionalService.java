package cl.duoc.vitairosm.profesionales.service;

import cl.duoc.vitairosm.profesionales.api.ProfesionalRequest;
import cl.duoc.vitairosm.profesionales.api.ProfesionalResponse;
import cl.duoc.vitairosm.profesionales.data.ProfesionalRepository;
import cl.duoc.vitairosm.profesionales.model.Profesional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProfesionalService {
    private final ProfesionalRepository repository;

    public ProfesionalService(ProfesionalRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProfesionalResponse> listar() {
        return repository.findAll().stream().map(ProfesionalResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProfesionalResponse obtener(Long id) {
        return ProfesionalResponse.from(buscar(id));
    }

    @Transactional
    public ProfesionalResponse crear(ProfesionalRequest request) {
        Profesional profesional = new Profesional(request.nombre(), request.especialidad(), request.horarios());
        return ProfesionalResponse.from(repository.save(profesional));
    }

    @Transactional
    public ProfesionalResponse actualizar(Long id, ProfesionalRequest request) {
        Profesional profesional = buscar(id);
        profesional.actualizar(request.nombre(), request.especialidad(), request.horarios());
        return ProfesionalResponse.from(repository.save(profesional));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Profesional buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado"));
    }
}
