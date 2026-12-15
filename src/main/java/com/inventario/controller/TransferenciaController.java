package com.inventario.controller;

import com.inventario.dto.TransferenciaForm;
import com.inventario.repository.DepositoRepository;
import com.inventario.repository.ProductoRepository;
import com.inventario.service.TransferenciaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/transferencias")
public class TransferenciaController {
    private final TransferenciaService transferencias;
    private final DepositoRepository depositos;
    private final ProductoRepository productos;

    public TransferenciaController(TransferenciaService transferencias,
                                   DepositoRepository depositos, ProductoRepository productos) {
        this.transferencias = transferencias;
        this.depositos = depositos;
        this.productos = productos;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("transferencias", transferencias.listar());
        return "transferencias/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        prepararFormulario(model, new TransferenciaForm());
        return "transferencias/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") TransferenciaForm form,
                        BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "transferencias/formulario";
        }
        try {
            var transferencia = transferencias.crear(form.getOrigenId(), form.getDestinoId(),
                form.getProductoId(), form.getCantidad());
            flash.addFlashAttribute("mensaje", "Transferencia creada como borrador. Revisá los datos y luego enviala.");
            flash.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/transferencias/" + transferencia.getId();
        } catch (IllegalArgumentException ex) {
            result.reject("transferencia.error", ex.getMessage());
            prepararFormulario(model, form);
            return "transferencias/formulario";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model, RedirectAttributes flash) {
        try {
            model.addAttribute("transferencia", transferencias.buscar(id));
            return "transferencias/detalle";
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("tipoMensaje", "error");
            return "redirect:/transferencias";
        }
    }

    @PostMapping("/{id}/enviar")
    public String enviar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            transferencias.enviar(id);
            flash.addFlashAttribute("mensaje", "Transferencia enviada. El stock se descontó del depósito de origen.");
            flash.addFlashAttribute("tipoMensaje", "success");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("tipoMensaje", "error");
        }
        return "redirect:/transferencias/" + id;
    }

    @PostMapping("/{id}/recibir")
    public String recibir(@PathVariable Long id, RedirectAttributes flash) {
        try {
            transferencias.recibir(id);
            flash.addFlashAttribute("mensaje", "Transferencia recibida. El stock se acreditó en el depósito de destino.");
            flash.addFlashAttribute("tipoMensaje", "success");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("tipoMensaje", "error");
        }
        return "redirect:/transferencias/" + id;
    }

    private void prepararFormulario(Model model, TransferenciaForm form) {
        model.addAttribute("form", form);
        model.addAttribute("depositos", depositos.findByActivoTrueOrderByNombreAsc());
        model.addAttribute("productos", productos.buscarActivos(null));
    }
}
