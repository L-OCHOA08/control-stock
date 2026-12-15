package com.inventario.model;

import jakarta.persistence.*;

@Entity
@Table(name = "depositos")
public class Deposito {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;
    @Column(nullable = false, length = 120)
    private String nombre;
    @Column(length = 30)
    private String tipo;
    @Column(length = 220)
    private String direccion;
    @Column(nullable = false)
    private boolean activo = true;

    protected Deposito() {}
    public Deposito(String codigo, String nombre, String tipo, String direccion) {
        actualizar(codigo, nombre, tipo, direccion);
    }
    public void actualizar(String codigo, String nombre, String tipo, String direccion) {
        this.codigo = codigo.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.tipo = tipo == null || tipo.isBlank() ? null : tipo.trim();
        this.direccion = direccion == null || direccion.isBlank() ? null : direccion.trim();
    }
    public void desactivar() { this.activo = false; }
    public void reactivar() { this.activo = true; }
    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public String getDireccion() { return direccion; }
    public boolean isActivo() { return activo; }
}
