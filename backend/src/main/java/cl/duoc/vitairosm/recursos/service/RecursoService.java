package cl.duoc.vitairosm.recursos.service;

import cl.duoc.vitairosm.recursos.api.RecursoRequest;
import cl.duoc.vitairosm.recursos.api.RecursoResponse;
import cl.duoc.vitairosm.recursos.data.RecursoRepository;
import cl.duoc.vitairosm.recursos.model.Recurso;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RecursoService {
    private final RecursoRepository repository;

    public RecursoService(RecursoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<RecursoResponse> listar() {
        return repository.findAll().stream().map(RecursoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RecursoResponse obtener(Long id) {
        return RecursoResponse.from(buscar(id));
    }

    @Transactional
    public RecursoResponse crear(RecursoRequest request) {
        Recurso recurso = new Recurso(
                request.titulo().trim(), request.descripcion().trim(), request.categoria().trim(),
                request.emoji().trim(), request.duracion().trim(), request.pasos()
        );
        return RecursoResponse.from(repository.save(recurso));
    }

    @Transactional
    public RecursoResponse actualizar(Long id, RecursoRequest request) {
        Recurso recurso = buscar(id);
        recurso.actualizar(
                request.titulo().trim(), request.descripcion().trim(), request.categoria().trim(),
                request.emoji().trim(), request.duracion().trim(), request.pasos()
        );
        return RecursoResponse.from(repository.save(recurso));
    }

    @Transactional
    public void eliminar(Long id) {
        Recurso recurso = buscar(id);
        repository.delete(recurso);
    }

    private Recurso buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso no encontrado"));
    }
}
