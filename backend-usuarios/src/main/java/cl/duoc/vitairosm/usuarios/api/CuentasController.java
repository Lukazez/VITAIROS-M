package cl.duoc.vitairosm.usuarios.api;

import cl.duoc.vitairosm.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class CuentasController {
    private final UsuarioService service;
    public CuentasController(UsuarioService service) { this.service = service; }

    @GetMapping
    public List<UsuarioResponses.Cuenta> listar(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return service.listar(authorization);
    }

    @PutMapping("/{id}/rol")
    public UsuarioResponses.Cuenta cambiarRol(@PathVariable Integer id, @Valid @RequestBody UsuarioRequests.CambioRol request,
                                               @RequestHeader(value = "Authorization", required = false) String authorization) {
        return service.cambiarRol(id, request, authorization);
    }

    @PutMapping("/{id}/perfil")
    public UsuarioResponses.Cuenta actualizarPerfil(@PathVariable Integer id, @Valid @RequestBody UsuarioRequests.EdicionPerfil request,
                                                     @RequestHeader(value = "Authorization", required = false) String authorization) {
        return service.actualizarPerfil(id, request, authorization);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Integer id,
                         @RequestHeader(value = "Authorization", required = false) String authorization) {
        service.eliminarCuenta(id, authorization);
    }
}
