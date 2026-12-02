package org.signbb.backend.seguridad;

import java.time.Instant;
import java.util.Locale;

import org.signbb.backend.seguridad.datos.entidades.UsuarioEntity;
import org.signbb.backend.seguridad.datos.repositorios.RepositorioUsuario;
import org.signbb.backend.seguridad.modelo.Rol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Siembra el curador inicial al arrancar: si no existe ningún
 * MEDICO_CURADOR, crea uno con {@code signbb.seguridad.curador-inicial.*}
 * (variables {@code SIGNBB_CURADOR_CORREO} y
 * {@code SIGNBB_CURADOR_CONTRASENA}). Ese curador crea los médicos por
 * {@code POST /api/usuarios}. Si ya hay uno, no hace nada.
 */
@Component
@Order(10)
public class InicializadorSeguridad implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(InicializadorSeguridad.class);

    private final RepositorioUsuario usuarios;
    private final PasswordEncoder codificador;
    private final String nombre;
    private final String correo;
    private final String contrasena;

    /** Inyecta el repositorio, el codificador y los datos del curador inicial. */
    public InicializadorSeguridad(RepositorioUsuario usuarios, PasswordEncoder codificador,
            @Value("${signbb.seguridad.curador-inicial.nombre:Curador SignBB}") String nombre,
            @Value("${signbb.seguridad.curador-inicial.correo}") String correo,
            @Value("${signbb.seguridad.curador-inicial.contrasena}") String contrasena) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.nombre = nombre;
        this.correo = correo.trim().toLowerCase(Locale.ROOT);
        this.contrasena = contrasena;
    }

    @Override
    public void run(String... args) {
        if (usuarios.existsByRol(Rol.MEDICO_CURADOR)) {
            return;
        }
        UsuarioEntity u = new UsuarioEntity();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setHashContrasena(codificador.encode(contrasena));
        u.setRol(Rol.MEDICO_CURADOR);
        u.setActivo(true);
        u.setCreadoEn(Instant.now());
        usuarios.save(u);
        log.warn("Se creó el curador inicial {}. Cambia su contraseña (SIGNBB_CURADOR_CONTRASENA) "
                + "fuera de desarrollo.", correo);
    }
}
