package com.inventario.model;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.LocalDateTime;
@Entity @Table(name="caja_movimientos",indexes={@Index(name="idx_caja_mov_sesion",columnList="sesion_id"),@Index(name="idx_caja_mov_fecha",columnList="fecha"),
@Index(name="uk_caja_mov_origen",columnList="origen_tipo,origen_id",unique=true)})
public class CajaMovimiento {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="sesion_id",nullable=false) private CajaSesion sesion;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=10) private TipoCajaMovimiento tipo;
 @Column(nullable=false,length=120) private String concepto;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal importe;
 @Column(nullable=false,length=30) private String medio;
 @Column(nullable=false,length=80) private String usuario;
 @Column(nullable=false) private LocalDateTime fecha;
 @Column(name="origen_tipo",length=30) private String origenTipo;
 @Column(name="origen_id") private Long origenId;
 protected CajaMovimiento(){}
 public CajaMovimiento(CajaSesion sesion,TipoCajaMovimiento tipo,String concepto,BigDecimal importe,String medio,String usuario){this.sesion=sesion;this.tipo=tipo;this.concepto=concepto;this.importe=importe;this.medio=medio;this.usuario=usuario;this.fecha=LocalDateTime.now();}
 public CajaMovimiento(CajaSesion sesion,TipoCajaMovimiento tipo,String concepto,BigDecimal importe,String medio,String usuario,String origenTipo,Long origenId){this(sesion,tipo,concepto,importe,medio,usuario);this.origenTipo=origenTipo;this.origenId=origenId;}
 public Long getId(){return id;} public String getOrigenTipo(){return origenTipo;} public Long getOrigenId(){return origenId;} public CajaSesion getSesion(){return sesion;} public TipoCajaMovimiento getTipo(){return tipo;} public String getConcepto(){return concepto;} public BigDecimal getImporte(){return importe;} public String getMedio(){return medio;} public String getUsuario(){return usuario;} public LocalDateTime getFecha(){return fecha;}
}
