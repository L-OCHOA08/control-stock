package com.inventario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DepositoForm {
    @NotBlank(message = "El código es obligatorio.")
    @Size(max = 30, message = "El código no puede superar los 30 caracteres.")
    private String codigo;
    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres.")
    private String nombre;
    @Size(max = 30, message = "El tipo no puede superar los 30 caracteres.")
    private String tipo;
    @Size(max = 220, message = "La dirección no puede superar los 220 caracteres.")
    private String direccion;
    public String getCodigo(){return codigo;} public void setCodigo(String v){codigo=v;}
    public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;}
    public String getTipo(){return tipo;} public void setTipo(String v){tipo=v;}
    public String getDireccion(){return direccion;} public void setDireccion(String v){direccion=v;}
}
