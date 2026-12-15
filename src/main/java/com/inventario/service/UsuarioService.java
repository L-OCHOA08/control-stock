package com.inventario.service;

import com.inventario.dto.UsuarioForm;
import com.inventario.model.Rol;
import com.inventario.model.Usuario;
import com.inventario.repository.UsuarioRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarios.findAll().stream()
                .sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el usuario."));
    }

    @Transactional(readOnly = true)
    public UsuarioForm convertirAForm(Usuario usuario) {
        UsuarioForm form = new UsuarioForm();
        form.setNombre(usuario.getNombre());
        form.setEmail(usuario.getEmail());
        form.setRoles(new java.util.HashSet<>(usuario.getRoles()));
        form.setPassword("");
        return form;
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "CREAR", entidad = "USUARIO", detalle = "Alta de usuario")
    public void crear(UsuarioForm form) {
        String email = normalizarEmail(form.getEmail());
        validarEmailDisponible(email, null);
        if (form.getPassword() == null || form.getPassword().isBlank() || form.getPassword().length() < 12) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 12 caracteres.");
        }
        Usuario usuario = new Usuario(form.getNombre().trim(), email,
                encoder.encode(form.getPassword()), form.getRoles());
        usuarios.save(usuario);
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "MODIFICAR", entidad = "USUARIO", detalle = "Actualización de usuario y roles")
    public void actualizar(Long id, UsuarioForm form) {
        Usuario usuario = buscar(id);
        String email = normalizarEmail(form.getEmail());
        validarEmailDisponible(email, id);
        validarNoEliminarUltimoAdministrador(usuario, form.getRoles(), usuario.isActivo());
        usuario.actualizarDatos(form.getNombre().trim(), email, form.getRoles());
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            if (form.getPassword().length() < 12) {
                throw new IllegalArgumentException("La contraseña debe tener al menos 12 caracteres.");
            }
            usuario.cambiarPassword(encoder.encode(form.getPassword()));
        }
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "DESACTIVAR", entidad = "USUARIO", detalle = "Desactivación de usuario")
    public void desactivar(Long id) {
        Usuario usuario = buscar(id);
        validarNoEliminarUltimoAdministrador(usuario, java.util.Set.of(), false);
        usuario.setActivo(false);
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "REACTIVAR", entidad = "USUARIO", detalle = "Reactivación de usuario")
    public void reactivar(Long id) {
        buscar(id).setActivo(true);
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private void validarEmailDisponible(String email, Long id) {
        boolean duplicado = id == null
                ? usuarios.existsByEmailIgnoreCase(email)
                : usuarios.existsByEmailIgnoreCaseAndIdNot(email, id);
        if (duplicado) throw new IllegalArgumentException("Ya existe un usuario registrado con ese email.");
    }

    private void validarNoEliminarUltimoAdministrador(Usuario usuario, java.util.Set<Rol> nuevosRoles, boolean seguiraActivo) {
        boolean eraAdminActivo = usuario.isActivo() && usuario.getRoles().contains(Rol.ADMINISTRADOR);
        boolean seguiraAdminActivo = seguiraActivo && nuevosRoles.contains(Rol.ADMINISTRADOR);
        if (!eraAdminActivo || seguiraAdminActivo) return;
        long otrosAdministradores = usuarios.findAll().stream()
                .filter(u -> !u.getId().equals(usuario.getId()))
                .filter(Usuario::isActivo)
                .filter(u -> u.getRoles().contains(Rol.ADMINISTRADOR))
                .count();
        if (otrosAdministradores == 0) {
            throw new IllegalArgumentException("No podés desactivar o quitar el rol del último administrador activo.");
        }
    }
}
