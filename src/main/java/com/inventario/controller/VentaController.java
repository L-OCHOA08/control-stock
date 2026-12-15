package com.inventario.controller;

import com.inventario.dto.VentaForm;
import com.inventario.repository.DepositoRepository;
import com.inventario.repository.ProductoRepository;
import com.inventario.repository.UsuarioRepository;
import com.inventario.repository.ClienteRepository;
import com.inventario.service.VentaService;
import com.inventario.service.ComprobantePdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ventas")
public class VentaController {
    private final VentaService ventas;
    private final DepositoRepository depositos;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final ComprobantePdfService comprobantesPdf;
    private final ClienteRepository clientes;

    public VentaController(VentaService ventas, DepositoRepository depositos,
            ProductoRepository productos, UsuarioRepository usuarios,
            ComprobantePdfService comprobantesPdf, ClienteRepository clientes) {
        this.ventas = ventas;
        this.depositos = depositos;
        this.productos = productos;
        this.usuarios = usuarios;
        this.comprobantesPdf = comprobantesPdf;
        this.clientes = clientes;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("ventas", ventas.listar());
        return "ventas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        prepararFormulario(model, new VentaForm());
        return "ventas/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") VentaForm form, BindingResult result,
            Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "ventas/formulario";
        }
        try {
            var venta = ventas.crear(form.getDepositoId(), form.getClienteId(), form.getItems(),
                    form.getNumeroComprobante(), form.getObservacion());
            flash.addFlashAttribute("mensaje", "Venta creada como borrador. El stock se descontará al confirmarla.");
            flash.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/ventas/" + venta.getId();
        } catch (IllegalArgumentException ex) {
            result.reject("venta.error", ex.getMessage());
            prepararFormulario(model, form);
            return "ventas/formulario";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("venta", ventas.buscar(id));
        return "ventas/detalle";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable Long id) {
        var venta = ventas.buscar(id);
        byte[] pdf = comprobantesPdf.venta(venta);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"venta-" + id + ".pdf\"")
                .body(pdf);
    }

    @PostMapping("/{id}/confirmar")
    public String confirmar(@PathVariable Long id, Authentication authentication, RedirectAttributes flash) {
        try {
            var vendedor = authentication == null ? null : usuarios.findByEmail(authentication.getName()).orElse(null);
            ventas.confirmar(id, vendedor, authentication == null ? null : authentication.getName());
            flash.addFlashAttribute("mensaje", "Venta confirmada. El stock fue descontado y el movimiento quedó registrado.");
            flash.addFlashAttribute("tipoMensaje", "success");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("tipoMensaje", "error");
        }
        return "redirect:/ventas/" + id;
    }

    private void prepararFormulario(Model model, VentaForm form) {
        model.addAttribute("form", form);
        model.addAttribute("depositos", depositos.findByActivoTrueOrderByNombreAsc());
        model.addAttribute("clientes", clientes.findByActivoTrueOrderByNombreAsc());
        model.addAttribute("productos", productos.buscarActivos(null));
    }
}
