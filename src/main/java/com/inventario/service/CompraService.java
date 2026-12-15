package com.inventario.service;

import com.inventario.model.*;
import com.inventario.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
public class CompraService {
 private final CompraRepository compras; private final ProveedorRepository proveedores; private final DepositoRepository depositos;
 private final ProductoRepository productos; private final ExistenciaRepository existencias; private final MovimientoStockRepository movimientos; private final CuentasPagarService cuentasPagar;
 public CompraService(CompraRepository c, ProveedorRepository p, DepositoRepository d, ProductoRepository pr, ExistenciaRepository e, MovimientoStockRepository m, CuentasPagarService cp){compras=c;proveedores=p;depositos=d;productos=pr;existencias=e;movimientos=m;cuentasPagar=cp;}
 @Transactional(readOnly=true) public List<Compra> listar(){return compras.findAllByOrderByCreadaDesc();}
 @Transactional(readOnly=true) public Compra buscar(Long id){return compras.findWithRelationsById(id).orElseThrow(()->new IllegalArgumentException("La compra no existe."));}
 @Transactional
 @com.inventario.audit.Auditable(accion="CREAR",entidad="COMPRA",detalle="Compra con múltiples productos registrada como borrador")
 public Compra crear(Long proveedorId, Long depositoId, List<com.inventario.dto.CompraItemForm> items, String comprobante, String observacion, boolean aCredito, java.time.LocalDate fechaVencimiento){
  Proveedor proveedor=proveedores.findById(proveedorId).filter(Proveedor::isActivo).orElseThrow(()->new IllegalArgumentException("El proveedor no existe o está inactivo."));
  Deposito deposito=depositos.findByIdAndActivoTrue(depositoId).orElseThrow(()->new IllegalArgumentException("El depósito no existe o está inactivo."));
  if(items==null||items.isEmpty())throw new IllegalArgumentException("Agregá al menos un producto a la compra.");
  if(items.size()>30)throw new IllegalArgumentException("Una compra admite hasta 30 productos distintos.");
  Set<Long> ids=new HashSet<>(); List<CompraDetalle> detalles=new ArrayList<>();
  for(var item:items){
   if(item==null||item.getProductoId()==null)throw new IllegalArgumentException("Seleccioná un producto en cada renglón.");
   BigDecimal cantidad=item.getCantidad(), costo=item.getCostoUnitario();
   if(cantidad==null||cantidad.signum()<=0||cantidad.scale()>3)throw new IllegalArgumentException("Cada cantidad debe ser mayor que cero y admitir hasta 3 decimales.");
   if(costo==null||costo.signum()<0||costo.scale()>2)throw new IllegalArgumentException("Cada costo debe ser no negativo y admitir hasta 2 decimales.");
   if(!ids.add(item.getProductoId()))throw new IllegalArgumentException("No repitas un producto en la misma compra; agrupá sus cantidades en un solo renglón.");
   Producto producto=productos.findById(item.getProductoId()).filter(Producto::isActivo).orElseThrow(()->new IllegalArgumentException("Uno de los productos no existe o está inactivo."));
   detalles.add(new CompraDetalle(producto,cantidad,costo));
  }
  Compra compra=new Compra(proveedor,deposito,detalles,comprobante,observacion);
  compra.configurarCondicionPago(aCredito,fechaVencimiento);
  return compras.save(compra);
 }
 @Transactional
 @com.inventario.audit.Auditable(accion="RECIBIR",entidad="COMPRA",detalle="Recepción de compra y actualización de múltiples existencias")
 public void recibir(Long id, Usuario usuario){
  Compra compra=compras.buscarParaActualizar(id).orElseThrow(()->new IllegalArgumentException("La compra no existe."));
  if(compra.getEstado()!=EstadoCompra.BORRADOR)throw new IllegalArgumentException("Esta compra ya fue recibida.");
  if (!compra.getDeposito().isActivo()) throw new IllegalArgumentException("No se puede recibir la compra en un depósito inactivo.");
  List<CompraDetalle> lineas = new ArrayList<>(compra.getDetalles());
  lineas.sort(Comparator.comparing(d -> d.getProducto().getId()));
  for(CompraDetalle detalle:lineas){
   Producto producto=detalle.getProducto();
   if (!producto.isActivo()) throw new IllegalArgumentException("No se puede recibir un producto que fue desactivado: " + producto.getSku());
   Long productoId=producto.getId(), depositoId=compra.getDeposito().getId();
   Existencia existencia=existencias.buscarParaActualizar(productoId,depositoId).orElse(null);
   if(existencia==null) existencia=existencias.save(new Existencia(producto,compra.getDeposito(),BigDecimal.ZERO,BigDecimal.ZERO));
   existencia.sumar(detalle.getCantidad()); producto.actualizarCosto(detalle.getCostoUnitario());
   movimientos.save(new MovimientoStock(producto,compra.getDeposito(),TipoMovimiento.COMPRA,detalle.getCantidad(),existencia.getCantidad(),
    "Recepción de compra #"+compra.getId(),compra.getNumeroComprobante()==null?"COMPRA-"+compra.getId():compra.getNumeroComprobante(),usuario));
  }
  compra.marcarRecibida();
  if(compra.isaCredito()) cuentasPagar.registrarCargoCompra(compra);
 }
}
