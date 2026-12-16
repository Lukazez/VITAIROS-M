package cl.duoc.vitairosm.profesionales.api;

import cl.duoc.vitairosm.profesionales.model.Profesional;

import java.util.List;

public record ProfesionalResponse(Long id, String nombre, String especialidad, List<String> horarios) {
    public static ProfesionalResponse from(Profesional profesional) {
        return new ProfesionalResponse(profesional.getId(), profesional.getNombre(), profesional.getEspecialidad(), profesional.getHorarios());
    }
}
