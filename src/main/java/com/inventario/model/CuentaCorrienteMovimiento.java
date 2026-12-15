package com.inventario.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="cuentas_corrientes_movimientos")
public class CuentaCorrienteMovimiento {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="cliente_id") private Cliente cliente;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=10) private TipoCuentaMovimiento tipo;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal importe;
 @Column(length=180) private String concepto;
 @Column(length=30) private String medioPago;
 @Column(length=100) private String referencia;
 @Column(nullable=false) private LocalDateTime fecha=LocalDateTime.now();
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="venta_id") private Venta venta;
 protected CuentaCorrienteMovimiento(){}
 public CuentaCorrienteMovimiento(Cliente c,TipoCuentaMovimiento t,BigDecimal i,String concepto,String medio,String referencia,Venta venta){this.cliente=c;this.tipo=t;this.importe=i;this.concepto=concepto;this.medioPago=medio;this.referencia=referencia;this.venta=venta;}
 public Long getId(){return id;} public Cliente getCliente(){return cliente;} public TipoCuentaMovimiento getTipo(){return tipo;} public BigDecimal getImporte(){return importe;} public String getConcepto(){return concepto;} public String getMedioPago(){return medioPago;} public String getReferencia(){return referencia;} public LocalDateTime getFecha(){return fecha;} public Venta getVenta(){return venta;}
}
