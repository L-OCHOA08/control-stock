package com.inventario.controller;

import com.inventario.dto.ClienteForm;
import com.inventario.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clientes")
public class ClienteController {
    private final ClienteService clientes;
    private final CuentaCorrienteService cuenta;

    public ClienteController(ClienteService c, CuentaCorrienteService cc) {
        clientes = c;
        cuenta = cc;
    }

    @GetMapping
    public String listar(Model m) {
        m.addAttribute("clientes", clientes.listar());
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model m) {
        m.addAttribute("form", new ClienteForm());
        return "clientes/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") ClienteForm f, BindingResult r, Model m, RedirectAttributes flash) {
        if (r.hasErrors()) return "clientes/formulario";
        try {
            var c = clientes.crear(f);
            flash.addFlashAttribute("mensaje", "Cliente registrado correctamente.");
            return "redirect:/clientes/" + c.getId();
        } catch (IllegalArgumentException e) {
            r.reject("cliente.error", e.getMessage());
            return "clientes/formulario";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model m) {
        m.addAttribute("cliente", clientes.buscar(id));
        m.addAttribute("movimientos", clientes.movimientos(id));
        m.addAttribute("saldo", clientes.saldo(id));
        m.addAttribute("pago", new PagoForm());
        return "clientes/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model m) {
        m.addAttribute("form", clientes.formulario(clientes.buscar(id)));
        m.addAttribute("clienteId", id);
        return "clientes/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ClienteForm f, BindingResult r, Model m, RedirectAttributes flash) {
        if (r.hasErrors()) {
            m.addAttribute("clienteId", id);
            return "clientes/formulario";
        }
        try {
            clientes.actualizar(id, f);
            flash.addFlashAttribute("mensaje", "Cliente actualizado.");
            return "redirect:/clientes/" + id;
        } catch (IllegalArgumentException e) {
            r.reject("cliente.error", e.getMessage());
            m.addAttribute("clienteId", id);
            return "clientes/formulario";
        }
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id) {
        clientes.desactivar(id);
        return "redirect:/clientes";
    }

    @PostMapping("/{id}/reactivar")
    public String reactivar(@PathVariable Long id) {
        clientes.reactivar(id);
        return "redirect:/clientes";
    }

    @PostMapping("/{id}/pagos")
    public String pago(@PathVariable Long id, @ModelAttribute PagoForm f, Authentication auth, RedirectAttributes flash) {
        try {
            cuenta.registrarPago(id, f.importe, f.medioPago, f.referencia, auth.getName());
            flash.addFlashAttribute("mensaje", "Pago registrado correctamente.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clientes/" + id;
    }

    public static class PagoForm {
        public java.math.BigDecimal importe;
        public String medioPago;
        public String referencia;

        public java.math.BigDecimal getImporte() {
            return importe;
        }

        public void setImporte(java.math.BigDecimal v) {
            importe = v;
        }

        public String getMedioPago() {
            return medioPago;
        }

        public void setMedioPago(String v) {
            medioPago = v;
        }

        public String getReferencia() {
            return referencia;
        }

        public void setReferencia(String v) {
            referencia = v;
        }
    }
}
