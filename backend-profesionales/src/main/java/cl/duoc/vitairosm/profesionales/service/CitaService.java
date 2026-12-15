package cl.duoc.vitairosm.profesionales.service;

import cl.duoc.vitairosm.profesionales.api.CitaRequest;
import cl.duoc.vitairosm.profesionales.api.CitaResponse;
import cl.duoc.vitairosm.profesionales.data.CitaRepository;
import cl.duoc.vitairosm.profesionales.data.ProfesionalRepository;
import cl.duoc.vitairosm.profesionales.model.Cita;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CitaService {
    private final CitaRepository citas;
    private final ProfesionalRepository profesionales;

    public CitaService(CitaRepository citas, ProfesionalRepository profesionales) {
        this.citas = citas;
        this.profesionales = profesionales;
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> listar(Integer usuarioId) {
        List<Cita> resultado = usuarioId == null
                ? citas.findAllByOrderByIdDesc()
                : citas.findAllByUsuarioIdOrderByIdDesc(usuarioId);
        return resultado.stream().map(CitaResponse::from).toList();
    }

    @Transactional
    public CitaResponse agendar(CitaRequest request) {
        var profesional = profesionales.findById(request.profesionalId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado"));
        if (!profesional.getHorarios().contains(request.hora())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ese horario ya no está disponible");
        }
        if (citas.existsByProfesionalIdAndFechaAndHora(request.profesionalId(), request.fecha(), request.hora())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese horario ya fue reservado");
        }

        Cita cita = new Cita(request.usuarioId(), request.usuarioNombre(), request.usuarioCorreo(),
                profesional.getId(), profesional.getNombre(), profesional.getEspecialidad(),
                request.fecha(), request.hora(), request.motivo());
        try {
            return CitaResponse.from(citas.saveAndFlush(cita));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese horario ya fue reservado", e);
        }
    }

    @Transactional
    public void cancelar(Long id) {
        if (!citas.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada");
        citas.deleteById(id);
    }
}
