package com.inventario.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_eventos", indexes = {
    @Index(name = "idx_auditoria_fecha", columnList = "fecha"),
    @Index(name = "idx_auditoria_entidad", columnList = "entidad"),
    @Index(name = "idx_auditoria_usuario", columnList = "usuario")
})
public class AuditoriaEvento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80) private String usuario;
    @Column(nullable = false, length = 60) private String accion;
    @Column(nullable = false, length = 80) private String entidad;
    @Column(length = 80) private String referencia;
    @Column(length = 500) private String detalle;
    @Column(nullable = false) private LocalDateTime fecha;

    protected AuditoriaEvento() {}
    public AuditoriaEvento(String usuario, String accion, String entidad, String referencia, String detalle) {
        this.usuario = usuario; this.accion = accion; this.entidad = entidad;
        this.referencia = referencia; this.detalle = detalle; this.fecha = LocalDateTime.now();
    }
    public Long getId(){ return id; }
    public String getUsuario(){ return usuario; }
    public String getAccion(){ return accion; }
    public String getEntidad(){ return entidad; }
    public String getReferencia(){ return referencia; }
    public String getDetalle(){ return detalle; }
    public LocalDateTime getFecha(){ return fecha; }
}
