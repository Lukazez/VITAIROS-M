package cl.duoc.vitairosm.usuarios.service;

import cl.duoc.vitairosm.usuarios.api.UsuarioRequests;
import cl.duoc.vitairosm.usuarios.api.UsuarioResponses;
import cl.duoc.vitairosm.usuarios.data.UsuarioRepository;
import cl.duoc.vitairosm.usuarios.model.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class UsuarioService {
    private static final Set<String> ROLES = Set.of("USUARIO", "ORIENTADOR", "PROFESIONAL", "ADMINISTRADOR");
    private final UsuarioRepository repository;
    private final PasswordHasher passwordHasher = new PasswordHasher();
    private final SesionService sesiones;

    public UsuarioService(UsuarioRepository repository, SesionService sesiones) {
        this.repository = repository;
        this.sesiones = sesiones;
    }

    public UsuarioResponses.Cuenta registrar(UsuarioRequests.Registro request) {
        String correo = normalizarCorreo(request.correo());
        if (repository.existsByCorreoIgnoreCase(correo)) throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        // El registro público nunca permite escoger un rol privilegiado.
        Usuario creado = repository.save(new Usuario(request.nombre().trim(), correo, passwordHasher.hash(request.contrasena()), "USUARIO"));
        return cuenta(creado);
    }

    public UsuarioResponses.Sesion iniciar(UsuarioRequests.Login request) {
        Usuario usuario = repository.findByCorreoIgnoreCase(normalizarCorreo(request.correo()))
                .filter(cuenta -> passwordHasher.verify(request.contrasena(), cuenta.getContrasenaHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        return new UsuarioResponses.Sesion(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getRol(), sesiones.crear(usuario));
    }

    public List<UsuarioResponses.Cuenta> listar(String authorization) {
        sesiones.requireAdministrador(authorization);
        return repository.findAll().stream().map(UsuarioService::cuenta).toList();
    }

    public UsuarioResponses.Cuenta cambiarRol(Integer id, UsuarioRequests.CambioRol request, String authorization) {
        Usuario admin = sesiones.requireAdministrador(authorization);
        if (admin.getId().equals(id)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes cambiar tu propio rol");
        String rol = request.rol().trim().toUpperCase(Locale.ROOT);
        if (!ROLES.contains(rol)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol no válido");
        Usuario usuario = repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cuenta no encontrada"));
        usuario.setRol(rol);
        return cuenta(repository.save(usuario));
    }

    public UsuarioResponses.Cuenta actualizarPerfil(Integer id, UsuarioRequests.EdicionPerfil request, String authorization) {
        Usuario actual = sesiones.requireUsuario(authorization);
        if (!actual.getId().equals(id) && !actual.getRol().equals("ADMINISTRADOR")) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        String correo = normalizarCorreo(request.correo());
        repository.findByCorreoIgnoreCase(correo).filter(other -> !other.getId().equals(id))
                .ifPresent(other -> { throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está asociado a otra cuenta"); });
        actual.setNombre(request.nombre().trim());
        actual.setCorreo(correo);
        return cuenta(repository.save(actual));
    }

    public void eliminarCuenta(Integer id, String authorization) {
        Usuario admin = sesiones.requireAdministrador(authorization);
        if (admin.getId().equals(id)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta");
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cuenta no encontrada"));
        repository.delete(usuario);
        sesiones.revocar(id);
    }

    private static String normalizarCorreo(String correo) { return correo.trim().toLowerCase(Locale.ROOT); }
    private static UsuarioResponses.Cuenta cuenta(Usuario u) { return new UsuarioResponses.Cuenta(u.getId(), u.getNombre(), u.getCorreo(), u.getRol()); }
}
