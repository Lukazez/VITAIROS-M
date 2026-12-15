package cl.duoc.vitairosm.profesionales.data;

import cl.duoc.vitairosm.profesionales.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    boolean existsByProfesionalIdAndFechaAndHora(Long profesionalId, String fecha, String hora);
    List<Cita> findAllByOrderByIdDesc();
    List<Cita> findAllByUsuarioIdOrderByIdDesc(Integer usuarioId);
}
