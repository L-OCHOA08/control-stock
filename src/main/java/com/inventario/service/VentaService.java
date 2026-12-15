package com.inventario.service;

import com.inventario.model.*;
import com.inventario.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
public class VentaService {
 private final VentaRepository ventas; private final DepositoRepository depositos; private final ProductoRepository productos;
 private final ExistenciaRepository existencias; private final MovimientoStockRepository movimientos; private final ClienteRepository clientes; private final CuentaCorrienteService cuentaCorriente; private final CajaService caja;
 public VentaService(VentaRepository v,DepositoRepository d,ProductoRepository p,ExistenciaRepository e,MovimientoStockRepository m,ClienteRepository c,CuentaCorrienteService cc,CajaService caja){ventas=v;depositos=d;productos=p;existencias=e;movimientos=m;clientes=c;cuentaCorriente=cc;this.caja=caja;}
 @Transactional(readOnly=true) public List<Venta> listar(){return ventas.findAllByOrderByCreadaDesc();}
 @Transactional(readOnly=true) public Venta buscar(Long id){return ventas.findWithRelationsById(id).orElseThrow(()->new IllegalArgumentException("La venta no existe."));}
 @Transactional
 @com.inventario.audit.Auditable(accion="CREAR",entidad="VENTA",detalle="Venta con múltiples productos registrada como borrador")
 public Venta crear(Long depositoId,Long clienteId,List<com.inventario.dto.VentaItemForm> items,String comprobante,String observacion){
  Deposito deposito=depositos.findByIdAndActivoTrue(depositoId).orElseThrow(()->new IllegalArgumentException("El depósito no existe o está inactivo."));
  if(items==null||items.isEmpty())throw new IllegalArgumentException("Agregá al menos un producto a la venta.");
  if(items.size()>30)throw new IllegalArgumentException("Una venta admite hasta 30 productos distintos.");
  Set<Long> ids=new HashSet<>();List<VentaDetalle> detalles=new ArrayList<>();
  for(var item:items){
   if(item==null||item.getProductoId()==null)throw new IllegalArgumentException("Seleccioná un producto en cada renglón.");
   BigDecimal cantidad=item.getCantidad();
   if(cantidad==null||cantidad.signum()<=0||cantidad.scale()>3)throw new IllegalArgumentException("Cada cantidad debe ser mayor que cero y admitir hasta 3 decimales.");
   if(!ids.add(item.getProductoId()))throw new IllegalArgumentException("No repitas un producto en la misma venta; agrupá sus cantidades en un solo renglón.");
   Producto producto=productos.findById(item.getProductoId()).filter(Producto::isActivo).orElseThrow(()->new IllegalArgumentException("Uno de los productos no existe o está inactivo."));
   if(producto.getPrecio()==null||producto.getPrecio().signum()<0)throw new IllegalArgumentException("Uno de los productos no tiene un precio de venta válido.");
   detalles.add(new VentaDetalle(producto,cantidad,producto.getPrecio()));
  }
  Venta venta=new Venta(deposito,detalles,comprobante,observacion);
  if(clienteId!=null){Cliente cliente=clientes.findById(clienteId).filter(Cliente::isActivo).orElseThrow(()->new IllegalArgumentException("El cliente no existe o está inactivo."));venta.asignarCliente(cliente);}
  return ventas.save(venta);
 }
 @Transactional
 @com.inventario.audit.Auditable(accion="CONFIRMAR",entidad="VENTA",detalle="Confirmación de venta y descuento de múltiples existencias")
 public void confirmar(Long id,Usuario vendedor,String usuario){
  Venta venta=ventas.buscarParaActualizar(id).orElseThrow(()->new IllegalArgumentException("La venta no existe."));
  if(venta.getEstado()!=EstadoVenta.BORRADOR)throw new IllegalArgumentException("Esta venta ya fue confirmada.");
  if (!venta.getDeposito().isActivo()) throw new IllegalArgumentException("No se puede confirmar una venta de un depósito inactivo.");
  List<VentaDetalle> detalles=new ArrayList<>(venta.getDetalles());
  detalles.sort(Comparator.comparing(d->d.getProducto().getId()));
  Map<Long,Existencia> bloqueadas=new LinkedHashMap<>();
  // Primero se bloquean y validan TODAS las existencias. Si alguna falla, no se descuenta ninguna.
  for(VentaDetalle detalle:detalles){
   if (!detalle.getProducto().isActivo()) throw new IllegalArgumentException("No se puede vender un producto que fue desactivado: " + detalle.getProducto().getSku());
   Long productoId=detalle.getProducto().getId();
   Existencia existencia=existencias.buscarParaActualizar(productoId,venta.getDeposito().getId())
    .orElseThrow(()->new IllegalArgumentException("No existe una existencia para el producto "+detalle.getProducto().getSku()+" en el depósito seleccionado."));
   if(existencia.getCantidad().compareTo(detalle.getCantidad())<0)
    throw new IllegalArgumentException("Stock insuficiente para "+detalle.getProducto().getSku()+". Disponible: "+existencia.getCantidad()+"; solicitado: "+detalle.getCantidad());
   bloqueadas.put(productoId,existencia);
  }
  for(VentaDetalle detalle:detalles){
   Existencia existencia=bloqueadas.get(detalle.getProducto().getId()); existencia.restar(detalle.getCantidad());
   movimientos.save(new MovimientoStock(detalle.getProducto(),venta.getDeposito(),TipoMovimiento.VENTA,detalle.getCantidad(),existencia.getCantidad(),
    "Venta #"+venta.getId(),venta.getNumeroComprobante()==null?"VENTA-"+venta.getId():venta.getNumeroComprobante(),vendedor));
  }
  venta.confirmar(vendedor);
  if(venta.getCliente()!=null) cuentaCorriente.registrarCargo(venta.getCliente(),venta.getTotal(),"Venta #"+venta.getId(),venta);
  else caja.registrarAutomatico(usuario,"VENTA",venta.getId(),TipoCajaMovimiento.INGRESO,
          "Venta de contado #"+venta.getId(),venta.getTotal(),"Efectivo");
 }
}
