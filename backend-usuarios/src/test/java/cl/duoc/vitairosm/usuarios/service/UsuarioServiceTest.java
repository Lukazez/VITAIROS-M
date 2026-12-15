package cl.duoc.vitairosm.usuarios.service;

import cl.duoc.vitairosm.usuarios.api.UsuarioRequests;
import cl.duoc.vitairosm.usuarios.api.UsuarioResponses;
import cl.duoc.vitairosm.usuarios.data.UsuarioRepository;
import cl.duoc.vitairosm.usuarios.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {
    private UsuarioRepository repository;
    private SesionService sesionService;
    private UsuarioService service;

    @BeforeEach
    void preparar() {
        repository = mock(UsuarioRepository.class);
        sesionService = new SesionService(repository);
        service = new UsuarioService(repository, sesionService);
    }

    @Test
    void registroSiempreCreaUsuarioYGuardaHash() {
        when(repository.existsByCorreoIgnoreCase("nuevo@ejemplo.cl")).thenReturn(false);
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));

        UsuarioResponses.Cuenta cuenta = service.registrar(new UsuarioRequests.Registro("Nueva", " NUEVO@ejemplo.cl ", "clave1234"));

        assertEquals("nuevo@ejemplo.cl", cuenta.correo());
        assertEquals("USUARIO", cuenta.rol());
        var captor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(repository).save(captor.capture());
        assertNotEquals("clave1234", captor.getValue().getContrasenaHash());
        assertTrue(new PasswordHasher().verify("clave1234", captor.getValue().getContrasenaHash()));
    }

    @Test
    void correoDuplicadoNoSeRegistra() {
        when(repository.existsByCorreoIgnoreCase("repetido@ejemplo.cl")).thenReturn(true);
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> service.registrar(new UsuarioRequests.Registro("Otra", "repetido@ejemplo.cl", "clave1234"))).getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    void sesionCompruebaClaveYNoExponeHash() {
        PasswordHasher hasher = new PasswordHasher();
        Usuario usuario = new Usuario("Ana", "ana@ejemplo.cl", hasher.hash("clave1234"), "USUARIO");
        ReflectionTestUtils.setField(usuario, "id", 5);
        when(repository.findByCorreoIgnoreCase("ana@ejemplo.cl")).thenReturn(Optional.of(usuario));
        when(repository.findById(5)).thenReturn(Optional.of(usuario));

        assertThrows(ResponseStatusException.class,
                () -> service.iniciar(new UsuarioRequests.Login("ana@ejemplo.cl", "incorrecta")));
        UsuarioResponses.Sesion sesion = service.iniciar(new UsuarioRequests.Login("ana@ejemplo.cl", "clave1234"));

        assertEquals(5, sesion.id());
        assertEquals("USUARIO", sesion.rol());
        assertNotNull(sesion.token());
        assertFalse(sesion.toString().contains(usuario.getContrasenaHash()));
    }

    @Test
    void soloAdminAsignaRolYNoPuedeCambiarElPropio() {
        Usuario admin = new Usuario("Admin", "admin@vitairos.cl", "hash", "ADMINISTRADOR");
        ReflectionTestUtils.setField(admin, "id", 1);
        Usuario user = new Usuario("User", "user@ejemplo.cl", "hash", "USUARIO");
        ReflectionTestUtils.setField(user, "id", 2);
        when(repository.findById(1)).thenReturn(Optional.of(admin));
        when(repository.findById(2)).thenReturn(Optional.of(user));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        String token = sesionService.crear(admin);
        String userToken = sesionService.crear(user);

        assertEquals(403, assertThrows(ResponseStatusException.class,
                () -> service.listar("Bearer " + userToken)).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> service.cambiarRol(1, new UsuarioRequests.CambioRol("USUARIO"), "Bearer " + token)).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> service.cambiarRol(2, new UsuarioRequests.CambioRol("INVITADO"), "Bearer " + token)).getStatusCode().value());
        assertEquals("ORIENTADOR", service.cambiarRol(2, new UsuarioRequests.CambioRol("orientador"), "Bearer " + token).rol());
    }
}
