package cl.duoc.vitairosm.recursos.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RecursoRequest(
        @NotBlank @Size(max = 90) String titulo,
        @NotBlank @Size(max = 500) String descripcion,
        @NotBlank @Size(max = 40) String categoria,
        @NotBlank @Size(max = 8) String emoji,
        @NotBlank @Size(max = 30) String duracion,
        @NotEmpty @Size(max = 8) List<@NotBlank @Size(max = 240) String> pasos
) {}
