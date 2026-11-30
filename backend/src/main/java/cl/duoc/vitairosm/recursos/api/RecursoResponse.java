package cl.duoc.vitairosm.recursos.api;

import cl.duoc.vitairosm.recursos.model.Recurso;

import java.util.List;

public record RecursoResponse(
        Long id,
        String titulo,
        String descripcion,
        String categoria,
        String emoji,
        String duracion,
        List<String> pasos
) {
    public static RecursoResponse from(Recurso recurso) {
        return new RecursoResponse(
                recurso.getId(), recurso.getTitulo(), recurso.getDescripcion(), recurso.getCategoria(),
                recurso.getEmoji(), recurso.getDuracion(), recurso.getPasos()
        );
    }
}
