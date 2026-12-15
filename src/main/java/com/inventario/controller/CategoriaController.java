package com.inventario.controller;

import com.inventario.dto.CategoriaForm;
import com.inventario.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {
    private final CategoriaService service;
    public CategoriaController(CategoriaService service) { this.service = service; }
    @GetMapping public String listar(Model model) { model.addAttribute("categorias", service.listarActivas()); return "categorias/lista"; }
    @GetMapping("/inactivas") public String inactivas(Model model) { model.addAttribute("categorias", service.listarInactivas()); return "categorias/inactivas"; }
    @GetMapping("/nuevo") public String nuevo(Model model) { model.addAttribute("form", new CategoriaForm()); model.addAttribute("titulo", "Nueva categoría"); return "categorias/formulario"; }
    @PostMapping public String crear(@Valid @ModelAttribute("form") CategoriaForm form, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { model.addAttribute("titulo", "Nueva categoría"); return "categorias/formulario"; }
        try { service.crear(form); flash.addFlashAttribute("mensaje", "Categoría creada correctamente."); flash.addFlashAttribute("tipoMensaje", "success"); return "redirect:/categorias"; }
        catch (IllegalArgumentException ex) { result.reject("categoria.error", ex.getMessage()); model.addAttribute("titulo", "Nueva categoría"); return "categorias/formulario"; }
    }
    @GetMapping("/{id}/editar") public String editar(@PathVariable Long id, Model model) { var c = service.buscar(id); model.addAttribute("form", service.convertirAForm(c)); model.addAttribute("categoriaId", id); model.addAttribute("titulo", "Editar categoría"); return "categorias/formulario"; }
    @PostMapping("/{id}") public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") CategoriaForm form, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { model.addAttribute("categoriaId", id); model.addAttribute("titulo", "Editar categoría"); return "categorias/formulario"; }
        try { service.actualizar(id, form); flash.addFlashAttribute("mensaje", "Categoría actualizada correctamente."); flash.addFlashAttribute("tipoMensaje", "success"); return "redirect:/categorias"; }
        catch (IllegalArgumentException ex) { result.reject("categoria.error", ex.getMessage()); model.addAttribute("categoriaId", id); model.addAttribute("titulo", "Editar categoría"); return "categorias/formulario"; }
    }
    @PostMapping("/{id}/desactivar") public String desactivar(@PathVariable Long id, RedirectAttributes flash) { service.desactivar(id); flash.addFlashAttribute("mensaje", "Categoría desactivada."); flash.addFlashAttribute("tipoMensaje", "success"); return "redirect:/categorias"; }
    @PostMapping("/{id}/reactivar") public String reactivar(@PathVariable Long id, RedirectAttributes flash) { service.reactivar(id); flash.addFlashAttribute("mensaje", "Categoría reactivada."); flash.addFlashAttribute("tipoMensaje", "success"); return "redirect:/categorias/inactivas"; }
}
