package com.inventario.controller;

import com.inventario.dto.CompraForm;
import com.inventario.repository.DepositoRepository;
import com.inventario.repository.ProductoRepository;
import com.inventario.repository.ProveedorRepository;
import com.inventario.repository.UsuarioRepository;
import com.inventario.service.CompraService;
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
@RequestMapping("/compras")
public class CompraController {
    private final CompraService compras;
    private final ProveedorRepository proveedores;
    private final DepositoRepository depositos;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final ComprobantePdfService comprobantesPdf;

    public CompraController(CompraService compras, ProveedorRepository proveedores,
            DepositoRepository depositos, ProductoRepository productos, UsuarioRepository usuarios,
            ComprobantePdfService comprobantesPdf) {
        this.compras = compras;
        this.proveedores = proveedores;
        this.depositos = depositos;
        this.productos = productos;
        this.usuarios = usuarios;
        this.comprobantesPdf = comprobantesPdf;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("compras", compras.listar());
        return "compras/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        prepararFormulario(model, new CompraForm());
        return "compras/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") CompraForm form, BindingResult result,
            Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "compras/formulario";
        }
        try {
            var compra = compras.crear(form.getProveedorId(), form.getDepositoId(), form.getItems(),
                    form.getNumeroComprobante(), form.getObservacion(), form.isaCredito(), form.getFechaVencimiento());
            flash.addFlashAttribute("mensaje", "Compra creada como borrador. El stock y, si corresponde, la cuenta por pagar se actualizarán al confirmar la recepción.");
            flash.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/compras/" + compra.getId();
        } catch (IllegalArgumentException ex) {
            result.reject("compra.error", ex.getMessage());
            prepararFormulario(model, form);
            return "compras/formulario";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("compra", compras.buscar(id));
        return "compras/detalle";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable Long id) {
        var compra = compras.buscar(id);
        byte[] pdf = comprobantesPdf.compra(compra);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"compra-" + id + ".pdf\"")
                .body(pdf);
    }

    @PostMapping("/{id}/recibir")
    public String recibir(@PathVariable Long id, Authentication authentication, RedirectAttributes flash) {
        try {
            var usuario = authentication == null ? null : usuarios.findByEmail(authentication.getName()).orElse(null);
            compras.recibir(id, usuario);
            flash.addFlashAttribute("mensaje", "Recepción confirmada. Se actualizó el stock y, si la compra era a crédito, se registró la deuda al proveedor.");
            flash.addFlashAttribute("tipoMensaje", "success");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("tipoMensaje", "error");
        }
        return "redirect:/compras/" + id;
    }

    private void prepararFormulario(Model model, CompraForm form) {
        model.addAttribute("form", form);
        model.addAttribute("proveedores", proveedores.findByActivoTrueOrderByRazonSocialAsc());
        model.addAttribute("depositos", depositos.findByActivoTrueOrderByNombreAsc());
        model.addAttribute("productos", productos.buscarActivos(null));
    }
}
