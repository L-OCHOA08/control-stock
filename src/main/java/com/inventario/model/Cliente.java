package com.inventario.model;

import jakarta.persistence.*;

@Entity
@Table(name="clientes")
public class Cliente {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String nombre;
 @Column(length=20,unique=true) private String documento;
 @Column(length=30) private String telefono;
 @Column(length=150) private String email;
 @Column(length=220) private String direccion;
 @Column(nullable=false) private boolean activo=true;
 protected Cliente(){}
 public Cliente(String nombre,String documento,String telefono,String email,String direccion){actualizar(nombre,documento,telefono,email,direccion);}
 public void actualizar(String nombre,String documento,String telefono,String email,String direccion){this.nombre=nombre.trim();this.documento=limpiar(documento);this.telefono=limpiar(telefono);this.email=limpiar(email);this.direccion=limpiar(direccion);}
 private String limpiar(String s){return s==null||s.isBlank()?null:s.trim();}
 public void desactivar(){activo=false;} public void reactivar(){activo=true;}
 public Long getId(){return id;} public String getNombre(){return nombre;} public String getDocumento(){return documento;} public String getTelefono(){return telefono;} public String getEmail(){return email;} public String getDireccion(){return direccion;} public boolean isActivo(){return activo;}
}
