package com.inventario.service;

import com.inventario.dto.ProveedorCuentaResumen;
import com.inventario.model.*;
import com.inventario.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class CuentasPagarService {
    private final CuentaPagarMovimientoRepository movimientos;
    private final ProveedorRepository proveedores;
    private final CajaService caja;

    public CuentasPagarService(CuentaPagarMovimientoRepository movimientos, ProveedorRepository proveedores, CajaService caja) {
        this.movimientos=movimientos; this.proveedores=proveedores; this.caja=caja;
    }

    @Transactional
    public void registrarCargoCompra(Compra compra) {
        boolean yaExiste = movimientos.movimientosProveedor(compra.getProveedor().getId()).stream()
                .anyMatch(m -> m.getCompra()!=null && m.getCompra().getId().equals(compra.getId())
                        && m.getTipo()==TipoCuentaMovimiento.CARGO);
        if (!yaExiste) movimientos.save(new CuentaPagarMovimiento(compra.getProveedor(), compra,
                TipoCuentaMovimiento.CARGO, compra.getTotal(), "Compra a crédito #"+compra.getId(), null, compra.getNumeroComprobante()));
    }

    @Transactional(readOnly=true)
    public List<ProveedorCuentaResumen> resumenProveedores() {
        List<ProveedorCuentaResumen> resultado=new ArrayList<>();
        for(Proveedor p: proveedores.findAllByOrderByRazonSocialAsc()) {
            BigDecimal saldo=saldoDesde(movimientos.movimientosProveedor(p.getId()));
            if(saldo.signum()!=0) resultado.add(new ProveedorCuentaResumen(p,saldo));
        }
        return resultado;
    }

    @Transactional(readOnly=true)
    public List<CuentaPagarMovimiento> movimientos(Long proveedorId) {
        if(!proveedores.existsById(proveedorId)) throw new IllegalArgumentException("El proveedor no existe.");
        return movimientos.movimientosProveedor(proveedorId);
    }

    @Transactional(readOnly=true)
    public BigDecimal saldo(Long proveedorId) {
        if(!proveedores.existsById(proveedorId)) throw new IllegalArgumentException("El proveedor no existe.");
        return saldoDesde(movimientos.movimientosProveedor(proveedorId));
    }

    @Transactional(readOnly=true)
    public BigDecimal saldoCompra(Long compraId) {
        return movimientos.todos().stream()
                .filter(m -> m.getCompra()!=null && m.getCompra().getId().equals(compraId))
                .map(m -> m.getTipo()==TipoCuentaMovimiento.CARGO ? m.getImporte() : m.getImporte().negate())
                .reduce(BigDecimal.ZERO,BigDecimal::add);
    }

    @Transactional(readOnly=true)
    public List<CuentaPagarMovimiento> todosLosMovimientos() { return movimientos.todos(); }

    @Transactional
    @com.inventario.audit.Auditable(accion="REGISTRAR_PAGO", entidad="CUENTAS_POR_PAGAR", detalle="Pago aplicado a una compra de proveedor")
    public void registrarPago(Long proveedorId, Long compraId, BigDecimal importe, String medio, String referencia,String usuario) {
        Proveedor p=proveedores.findById(proveedorId).orElseThrow(()->new IllegalArgumentException("El proveedor no existe."));
        CuentaPagarMovimiento cargo=movimientos.todos().stream()
                .filter(m -> m.getCompra()!=null && m.getCompra().getId().equals(compraId)
                        && m.getProveedor().getId().equals(proveedorId) && m.getTipo()==TipoCuentaMovimiento.CARGO)
                .findFirst().orElseThrow(()->new IllegalArgumentException("La compra seleccionada no tiene una deuda pendiente para este proveedor."));
        if(importe==null || importe.signum()<=0 || importe.scale()>2)
            throw new IllegalArgumentException("Ingresá un importe positivo con hasta dos decimales.");
        BigDecimal saldo=saldoCompra(compraId);
        if(saldo.signum()<=0) throw new IllegalArgumentException("La compra seleccionada ya está cancelada.");
        if(importe.compareTo(saldo)>0) throw new IllegalArgumentException("El pago supera el saldo pendiente de esa compra: $"+saldo+".");
        if(medio==null || medio.isBlank()) throw new IllegalArgumentException("Seleccioná un medio de pago.");
        if(medio.trim().length()>30) throw new IllegalArgumentException("El medio de pago no puede superar los 30 caracteres.");
        if(referencia!=null && referencia.trim().length()>100) throw new IllegalArgumentException("La referencia no puede superar los 100 caracteres.");
        CuentaPagarMovimiento pago=movimientos.save(new CuentaPagarMovimiento(p,cargo.getCompra(),TipoCuentaMovimiento.PAGO,importe,
                "Pago de compra #"+compraId,medio,referencia==null?null:referencia.trim()));
        caja.registrarAutomatico(usuario,"PAGO_PROVEEDOR",pago.getId(),TipoCajaMovimiento.EGRESO,
                "Pago a proveedor: "+p.getRazonSocial()+" · Compra #"+compraId,importe,medio);
    }

    private BigDecimal saldoDesde(List<CuentaPagarMovimiento> lista) {
        return lista.stream().map(m -> m.getTipo()==TipoCuentaMovimiento.CARGO ? m.getImporte() : m.getImporte().negate())
                .reduce(BigDecimal.ZERO,BigDecimal::add);
    }
}
