package cl.duoc.vitairosm.profesionales.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProfesionalRequest(
        @NotBlank @Size(max = 90) String nombre,
        @NotBlank @Size(max = 100) String especialidad,
        @NotEmpty @Size(max = 12) List<@NotBlank @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$") String> horarios
) {}
