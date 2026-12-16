package cl.duoc.vitairosm.profesionales.api;

import cl.duoc.vitairosm.profesionales.model.Cita;

public record CitaResponse(
        Long id,
        Integer usuarioId,
        String usuarioNombre,
        String usuarioCorreo,
        Long profesionalId,
        String profesional,
        String especialidad,
        String fecha,
        String hora,
        String motivo,
        String estado
) {
    public static CitaResponse from(Cita cita) {
        return new CitaResponse(cita.getId(), cita.getUsuarioId(), cita.getUsuarioNombre(),
                cita.getUsuarioCorreo(), cita.getProfesionalId(), cita.getProfesional(),
                cita.getEspecialidad(), cita.getFecha(), cita.getHora(), cita.getMotivo(), cita.getEstado());
    }
}
