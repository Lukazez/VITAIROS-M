package cl.duoc.vitairosm.usuarios.service;

import cl.duoc.vitairosm.usuarios.data.UsuarioRepository;
import cl.duoc.vitairosm.usuarios.model.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SesionService {
    private final UsuarioRepository repository;
    private final ConcurrentHashMap<String, Integer> sesiones = new ConcurrentHashMap<>();

    public SesionService(UsuarioRepository repository) { this.repository = repository; }

    public String crear(Usuario usuario) {
        String token = UUID.randomUUID().toString();
        sesiones.put(token, usuario.getId());
        return token;
    }

    public Usuario requireUsuario(String authorization) {
        String token = extraerToken(authorization);
        Integer id = sesiones.get(token);
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión nuevamente");
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    public Usuario requireAdministrador(String authorization) {
        Usuario usuario = requireUsuario(authorization);
        if (!usuario.getRol().equals("ADMINISTRADOR")) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el administrador puede realizar esta acción");
        return usuario;
    }

    public void revocar(Integer id) {
        sesiones.entrySet().removeIf(entry -> entry.getValue().equals(id));
    }

    private String extraerToken(String header) {
        if (header == null || !header.startsWith("Bearer ")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión requerida");
        return header.substring(7).trim();
    }
}
