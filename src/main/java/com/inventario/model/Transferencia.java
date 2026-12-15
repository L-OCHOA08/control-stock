package com.inventario.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="transferencias")
public class Transferencia {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="deposito_origen_id") private Deposito origen;
    @ManyToOne(optional=false) @JoinColumn(name="deposito_destino_id") private Deposito destino;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private EstadoTransferencia estado = EstadoTransferencia.BORRADOR;
    @Column(nullable=false) private LocalDateTime creada = LocalDateTime.now();
    private LocalDateTime enviada;
    private LocalDateTime recibida;
    @OneToMany(mappedBy="transferencia", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<TransferenciaDetalle> detalles = new ArrayList<>();
    protected Transferencia() {}
    public Transferencia(Deposito origen, Deposito destino) {
        if (origen.getId().equals(destino.getId())) throw new IllegalArgumentException("Los depósitos deben ser distintos.");
        this.origen=origen; this.destino=destino;
    }
    public void agregarDetalle(TransferenciaDetalle detalle){ detalles.add(detalle); detalle.asociar(this); }
    public void marcarEnTransito(){ estado=EstadoTransferencia.EN_TRANSITO; enviada=LocalDateTime.now(); }
    public void marcarRecibida(){ estado=EstadoTransferencia.RECIBIDA; recibida=LocalDateTime.now(); }
    public Long getId(){return id;} public Deposito getOrigen(){return origen;}
    public Deposito getDestino(){return destino;} public EstadoTransferencia getEstado(){return estado;}
    public List<TransferenciaDetalle> getDetalles(){return detalles;}
    public LocalDateTime getCreada(){return creada;}
    public LocalDateTime getEnviada(){return enviada;}
    public LocalDateTime getRecibida(){return recibida;}
}
