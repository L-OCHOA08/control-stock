package com.inventario.config;

import com.inventario.model.*;
import com.inventario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Set;

@Configuration
public class DataInitializer {
    @Bean CommandLineRunner crearAdministrador(UsuarioRepository usuarios, PasswordEncoder encoder,
            @Value("${app.admin.nombre:Administrador}") String nombre,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password) {
        return args -> {
            if (email.isBlank() || password.isBlank()) {
                throw new IllegalStateException("Definí APP_ADMIN_EMAIL y APP_ADMIN_PASSWORD antes de iniciar la aplicación.");
            }
            if (password.length() < 12) {
                throw new IllegalStateException("La contraseña inicial del administrador debe tener al menos 12 caracteres.");
            }
            if (usuarios.findByEmail(email).isEmpty()) {
                usuarios.save(new Usuario(nombre,email,encoder.encode(password),Set.of(Rol.ADMINISTRADOR)));
            }
        };
    }
}
