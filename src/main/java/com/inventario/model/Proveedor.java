package com.inventario.model;

import jakarta.persistence.*;

@Entity
@Table(name = "proveedores")
public class Proveedor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String razonSocial;

    @Column(unique = true, length = 30)
    private String cuit;

    @Column(length = 150) private String email;
    @Column(length = 40) private String telefono;
    @Column(length = 220) private String direccion;
    @Column(nullable = false) private boolean activo = true;

    protected Proveedor() {}

    public Proveedor(String razonSocial, String cuit, String email, String telefono, String direccion) {
        actualizar(razonSocial, cuit, email, telefono, direccion);
        this.activo = true;
    }

    public void actualizar(String razonSocial, String cuit, String email, String telefono, String direccion) {
        this.razonSocial = razonSocial;
        this.cuit = cuit;
        this.email = email;
        this.telefono = telefono;
        this.direccion = direccion;
    }
    public void desactivar() { this.activo = false; }
    public void reactivar() { this.activo = true; }
    public Long getId() { return id; }
    public String getRazonSocial() { return razonSocial; }
    public String getCuit() { return cuit; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getDireccion() { return direccion; }
    public boolean isActivo() { return activo; }
}
