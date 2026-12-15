package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="caja_sesiones", indexes={@Index(name="idx_caja_estado_usuario",columnList="usuario_apertura,estado"),@Index(name="idx_caja_apertura",columnList="fechaApertura")})
public class CajaSesion {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=80) private String usuarioApertura;
 @Column(nullable=false) private LocalDateTime fechaApertura;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal saldoInicial;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=15) private EstadoCaja estado;
 private LocalDateTime fechaCierre;
 @Column(precision=14,scale=2) private BigDecimal saldoEsperado;
 @Column(precision=14,scale=2) private BigDecimal saldoReal;
 @Column(precision=14,scale=2) private BigDecimal diferencia;
 @Column(length=500) private String observacionesCierre;
 protected CajaSesion(){}
 public CajaSesion(String usuario, BigDecimal inicial){usuarioApertura=usuario;fechaApertura=LocalDateTime.now();saldoInicial=inicial;estado=EstadoCaja.ABIERTA;}
 public void cerrar(BigDecimal esperado,BigDecimal real,String observaciones){if(estado!=EstadoCaja.ABIERTA)throw new IllegalStateException("La caja ya está cerrada.");fechaCierre=LocalDateTime.now();saldoEsperado=esperado;saldoReal=real;diferencia=real.subtract(esperado);observacionesCierre=observaciones;estado=EstadoCaja.CERRADA;}
 public Long getId(){return id;} public String getUsuarioApertura(){return usuarioApertura;} public LocalDateTime getFechaApertura(){return fechaApertura;} public BigDecimal getSaldoInicial(){return saldoInicial;} public EstadoCaja getEstado(){return estado;} public LocalDateTime getFechaCierre(){return fechaCierre;} public BigDecimal getSaldoEsperado(){return saldoEsperado;} public BigDecimal getSaldoReal(){return saldoReal;} public BigDecimal getDiferencia(){return diferencia;} public String getObservacionesCierre(){return observacionesCierre;}
}
