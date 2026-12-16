package cl.duoc.vitairosm.profesionales.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CitaRequest(
        @NotNull @Positive Integer usuarioId,
        @NotBlank @Size(max = 90) String usuarioNombre,
        @NotBlank @Email @Size(max = 150) String usuarioCorreo,
        @NotNull @Positive Long profesionalId,
        @NotBlank @Size(max = 90) String profesional,
        @NotBlank @Size(max = 100) String especialidad,
        @NotBlank @Pattern(regexp = "^\\d{2}/\\d{2}/\\d{4}$") String fecha,
        @NotBlank @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$") String hora,
        @NotBlank @Size(min = 8, max = 300) String motivo
) {}
