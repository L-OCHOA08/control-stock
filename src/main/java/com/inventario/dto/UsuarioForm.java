package com.inventario.dto;

import com.inventario.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;

public class UsuarioForm {
    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 80, message = "El nombre no puede superar los 80 caracteres.")
    private String nombre;

    @NotBlank(message = "El email es obligatorio.")
    @Email(message = "Ingresá un email válido.")
    @Size(max = 150, message = "El email no puede superar los 150 caracteres.")
    private String email;

    // Vacía al editar significa conservar la contraseña actual.
    @Pattern(regexp = "^$|^.{12,}$", message = "La contraseña debe tener al menos 12 caracteres.")
    private String password;

    @NotEmpty(message = "Seleccioná al menos un rol.")
    private Set<Rol> roles = new HashSet<>();

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Set<Rol> getRoles() { return roles; }
    public void setRoles(Set<Rol> roles) { this.roles = roles; }
}
