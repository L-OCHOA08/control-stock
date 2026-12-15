package com.inventario.dto;
import jakarta.validation.constraints.*;
public class ClienteForm {
 @NotBlank(message="El nombre es obligatorio.") @Size(max=120) private String nombre;
 @Size(max=20) private String documento; @Size(max=30) private String telefono; @Email(message="Ingresá un email válido.") @Size(max=150) private String email; @Size(max=220) private String direccion;
 public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;} public String getDocumento(){return documento;} public void setDocumento(String v){documento=v;} public String getTelefono(){return telefono;} public void setTelefono(String v){telefono=v;} public String getEmail(){return email;} public void setEmail(String v){email=v;} public String getDireccion(){return direccion;} public void setDireccion(String v){direccion=v;}
}
