package com.inventario.controller;

import com.inventario.service.CuentasPagarService;
import com.inventario.dto.CompraPendienteResumen;
import com.inventario.model.EstadoCompra;
import com.inventario.service.ProveedorService;
import com.inventario.service.CompraService;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/cuentas-pagar")
public class CuentasPagarController {
    private final CuentasPagarService cuentas;
    private final ProveedorService proveedores;
    private final CompraService compras;

    public CuentasPagarController(CuentasPagarService cuentas, ProveedorService proveedores, CompraService compras) {
        this.cuentas=cuentas; this.proveedores=proveedores; this.compras=compras;
    }

    @GetMapping
    public String listar(Model model) {
        var resumen=cuentas.resumenProveedores();
        BigDecimal total=resumen.stream().map(r->r.saldo()).reduce(BigDecimal.ZERO,BigDecimal::add);
        var vencidas=compras.listar().stream()
                .filter(c->c.getEstado()==EstadoCompra.RECIBIDA && c.isaCredito()
                        && c.getFechaVencimiento()!=null && c.getFechaVencimiento().isBefore(LocalDate.now()))
                .map(c->new CompraPendienteResumen(c,cuentas.saldoCompra(c.getId())))
                .filter(r->r.saldo().signum()>0).toList();
        model.addAttribute("resumen",resumen);
        model.addAttribute("totalPendiente",total);
        model.addAttribute("comprasVencidas",vencidas);
        model.addAttribute("movimientos",cuentas.todosLosMovimientos().stream().limit(15).toList());
        return "cuentas-pagar/lista";
    }

    @GetMapping("/proveedores/{id}")
    public String detalleProveedor(@PathVariable Long id, Model model) {
        var proveedor=proveedores.buscar(id);
        model.addAttribute("proveedor",proveedor);
        model.addAttribute("saldo",cuentas.saldo(id));
        model.addAttribute("movimientos",cuentas.movimientos(id));
        var pendientes=compras.listar().stream()
                .filter(c->c.getProveedor().getId().equals(id) && c.getEstado()==EstadoCompra.RECIBIDA && c.isaCredito())
                .map(c->new CompraPendienteResumen(c,cuentas.saldoCompra(c.getId())))
                .filter(r->r.saldo().signum()>0).toList();
        model.addAttribute("comprasPendientes",pendientes);
        model.addAttribute("pago",new PagoForm());
        return "cuentas-pagar/proveedor";
    }

    @PostMapping("/proveedores/{id}/pagos")
    public String registrarPago(@PathVariable Long id, @ModelAttribute PagoForm form, Authentication auth, RedirectAttributes flash) {
        try {
            cuentas.registrarPago(id,form.getCompraId(),form.getImporte(),form.getMedioPago(),form.getReferencia(),auth.getName());
            flash.addFlashAttribute("mensaje","Pago registrado correctamente.");
            flash.addFlashAttribute("tipoMensaje","success");
        } catch(IllegalArgumentException ex) {
            flash.addFlashAttribute("mensaje",ex.getMessage());
            flash.addFlashAttribute("tipoMensaje","error");
        }
        return "redirect:/cuentas-pagar/proveedores/"+id;
    }

    public static class PagoForm {
        private Long compraId; private BigDecimal importe; private String medioPago; private String referencia;
        public Long getCompraId(){return compraId;} public void setCompraId(Long v){compraId=v;}
        public BigDecimal getImporte(){return importe;} public void setImporte(BigDecimal v){importe=v;}
        public String getMedioPago(){return medioPago;} public void setMedioPago(String v){medioPago=v;}
        public String getReferencia(){return referencia;} public void setReferencia(String v){referencia=v;}
    }
}
