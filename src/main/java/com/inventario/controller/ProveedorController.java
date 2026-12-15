package com.inventario.controller;

import com.inventario.dto.ProveedorForm;
import com.inventario.service.ProveedorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/proveedores")
public class ProveedorController {
    private final ProveedorService service;

    public ProveedorController(ProveedorService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("proveedores", service.listarActivos());
        return "proveedores/lista";
    }

    @GetMapping("/inactivos")
    public String inactivos(Model model) {
        model.addAttribute("proveedores", service.listarInactivos());
        return "proveedores/inactivas";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new ProveedorForm());
        model.addAttribute("titulo", "Nuevo proveedor");
        return "proveedores/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") ProveedorForm form, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("titulo", "Nuevo proveedor");
            return "proveedores/formulario";
        }
        try {
            service.crear(form);
            flash.addFlashAttribute("mensaje", "Proveedor creado correctamente.");
            flash.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/proveedores";
        } catch (IllegalArgumentException ex) {
            result.reject("proveedor.error", ex.getMessage());
            model.addAttribute("titulo", "Nuevo proveedor");
            return "proveedores/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        var p = service.buscar(id);
        model.addAttribute("form", service.convertirAForm(p));
        model.addAttribute("proveedorId", id);
        model.addAttribute("titulo", "Editar proveedor");
        return "proveedores/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ProveedorForm form, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("proveedorId", id);
            model.addAttribute("titulo", "Editar proveedor");
            return "proveedores/formulario";
        }
        try {
            service.actualizar(id, form);
            flash.addFlashAttribute("mensaje", "Proveedor actualizado correctamente.");
            flash.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/proveedores";
        } catch (IllegalArgumentException ex) {
            result.reject("proveedor.error", ex.getMessage());
            model.addAttribute("proveedorId", id);
            model.addAttribute("titulo", "Editar proveedor");
            return "proveedores/formulario";
        }
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes flash) {
        service.desactivar(id);
        flash.addFlashAttribute("mensaje", "Proveedor desactivado.");
        flash.addFlashAttribute("tipoMensaje", "success");
        return "redirect:/proveedores";
    }

    @PostMapping("/{id}/reactivar")
    public String reactivar(@PathVariable Long id, RedirectAttributes flash) {
        service.reactivar(id);
        flash.addFlashAttribute("mensaje", "Proveedor reactivado.");
        flash.addFlashAttribute("tipoMensaje", "success");
        return "redirect:/proveedores/inactivos";
    }
}
