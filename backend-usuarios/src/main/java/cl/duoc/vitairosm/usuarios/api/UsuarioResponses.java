package cl.duoc.vitairosm.usuarios.api;

public final class UsuarioResponses {
    private UsuarioResponses() {}

    public record Cuenta(Integer id, String nombre, String correo, String rol) {}
    public record Sesion(Integer id, String nombre, String correo, String rol, String token) {}
}
