package com.inventario.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_roles", joinColumns = @JoinColumn(name = "usuario_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false)
    private Set<Rol> roles = new HashSet<>();

    @Column(nullable = false)
    private boolean activo = true;

    protected Usuario() {}

    public Usuario(String nombre, String email, String password, Set<Rol> roles) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.roles = new HashSet<>(roles);
    }

    public void actualizarDatos(String nombre, String email, Set<Rol> roles) {
        this.nombre = nombre;
        this.email = email;
        this.roles.clear();
        this.roles.addAll(roles);
    }

    public void cambiarPassword(String password) { this.password = password; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Set<Rol> getRoles() { return roles; }
    public boolean isActivo() { return activo; }
}
