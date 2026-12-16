package cl.duoc.vitairosm.usuarios.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class UsuarioRequests {
    private UsuarioRequests() {}

    public record Registro(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Email @Size(max = 254) String correo,
            @NotBlank @Size(min = 8, max = 100) String contrasena) {}

    public record Login(@NotBlank @Email String correo, @NotBlank String contrasena) {}
    public record CambioRol(@NotBlank String rol) {}
    public record EdicionPerfil(@NotBlank @Size(max = 100) String nombre, @NotBlank @Email @Size(max = 254) String correo) {}
}
