package cl.duoc.vitairosm.usuarios.config;

import cl.duoc.vitairosm.usuarios.data.UsuarioRepository;
import cl.duoc.vitairosm.usuarios.model.Usuario;
import cl.duoc.vitairosm.usuarios.service.PasswordHasher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class CuentasDemo {
    private static final String CLAVE_DEMO_ANTERIOR = "VitaIros2026!";
    private static final String CLAVE_DEMO = "Vitairos2026";

    @Bean
    CommandLineRunner crearCuentasDemo(UsuarioRepository repository) {
        return args -> {
            PasswordHasher hasher = new PasswordHasher();
            Map<String, String[]> cuentas = Map.of(
                    "admin@vitairos.cl", new String[]{"Administración VITAIROS", "ADMINISTRADOR"},
                    "orientador@vitairos.cl", new String[]{"Orientación VITAIROS", "ORIENTADOR"},
                    "profesional@vitairos.cl", new String[]{"Profesional VITAIROS", "PROFESIONAL"},
                    "usuario@vitairos.cl", new String[]{"Usuario VITAIROS", "USUARIO"}
            );
            for (var cuenta : cuentas.entrySet()) {
                var existente = repository.findByCorreoIgnoreCase(cuenta.getKey());
                if (existente.isEmpty()) {
                    String[] datos = cuenta.getValue();
                    repository.save(new Usuario(datos[0], cuenta.getKey(), hasher.hash(CLAVE_DEMO), datos[1]));
                } else {
                    Usuario usuario = existente.get();
                    String hashActual = usuario.getContrasenaHash();
                    boolean esHashValido = hashActual != null && hashActual.startsWith("pbkdf2-sha256$");
                    boolean usaClaveActual = esHashValido && hasher.verify(CLAVE_DEMO, hashActual);
                    boolean usaClaveAnterior = esHashValido && !usaClaveActual && hasher.verify(CLAVE_DEMO_ANTERIOR, hashActual);
                    if (!usaClaveActual && (usaClaveAnterior || !esHashValido)) {
                        usuario.setContrasenaHash(hasher.hash(CLAVE_DEMO));
                        repository.save(usuario);
                    }
                }
            }
        };
    }
}
