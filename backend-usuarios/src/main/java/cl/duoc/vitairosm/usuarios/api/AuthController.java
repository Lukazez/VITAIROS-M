package cl.duoc.vitairosm.usuarios.api;

import cl.duoc.vitairosm.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class AuthController {
    private final UsuarioService service;
    public AuthController(UsuarioService service) { this.service = service; }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponses.Cuenta registrar(@Valid @RequestBody UsuarioRequests.Registro request) { return service.registrar(request); }

    @PostMapping("/login")
    public UsuarioResponses.Sesion iniciar(@Valid @RequestBody UsuarioRequests.Login request) { return service.iniciar(request); }
}
