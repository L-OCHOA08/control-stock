package com.inventario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ProveedorForm {
    @NotBlank(message = "La razón social es obligatoria.")
    @Size(max = 120, message = "La razón social no puede superar los 120 caracteres.")
    private String razonSocial;
    @Pattern(regexp = "^$|^[0-9]{11}$", message = "El CUIT debe contener 11 números, sin guiones.")
    private String cuit;
    @Email(message = "Ingresá un email válido.")
    @Size(max = 150, message = "El email no puede superar los 150 caracteres.")
    private String email;
    @Size(max = 40, message = "El teléfono no puede superar los 40 caracteres.")
    private String telefono;
    @Size(max = 220, message = "La dirección no puede superar los 220 caracteres.")
    private String direccion;
    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String v) { razonSocial = v; }
    public String getCuit() { return cuit; }
    public void setCuit(String v) { cuit = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String v) { telefono = v; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String v) { direccion = v; }
}
