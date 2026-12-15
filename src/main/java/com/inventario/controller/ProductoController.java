package com.inventario.controller;

import com.inventario.dto.ProductoForm;
import com.inventario.model.Producto;
import com.inventario.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("productos", productoService.listarActivos(q));
        model.addAttribute("q", q == null ? "" : q);
        return "productos/lista";
    }

    @GetMapping("/inactivos")
    public String listarInactivos(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("productos", productoService.listarInactivos(q));
        model.addAttribute("q", q == null ? "" : q);
        return "productos/inactivos";
    }

    @PostMapping("/{id}/reactivar")
    public String reactivar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productoService.reactivar(id);
            redirectAttributes.addFlashAttribute("mensaje", "El producto se reactivó correctamente.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensaje", ex.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        return "redirect:/productos/inactivos";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("productoForm", new ProductoForm());
        model.addAttribute("titulo", "Nuevo producto");
        cargarOpciones(model);
        return "productos/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("productoForm") ProductoForm form,
                        BindingResult result, Model model,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("titulo", "Nuevo producto");
            cargarOpciones(model);
            return "productos/formulario";
        }

        try {
            productoService.crear(form);
            redirectAttributes.addFlashAttribute("mensaje", "El producto se registró correctamente.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/productos";
        } catch (IllegalArgumentException ex) {
            result.reject("producto.error", ex.getMessage());
            model.addAttribute("titulo", "Nuevo producto");
            cargarOpciones(model);
            return "productos/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model model) {
        Producto producto = productoService.buscarPorId(id);
        model.addAttribute("productoForm", productoService.convertirAForm(producto));
        model.addAttribute("productoId", id);
        model.addAttribute("titulo", "Editar producto");
        cargarOpciones(model);
        return "productos/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("productoForm") ProductoForm form,
                             BindingResult result, Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("productoId", id);
            model.addAttribute("titulo", "Editar producto");
            cargarOpciones(model);
            return "productos/formulario";
        }

        try {
            productoService.actualizar(id, form);
            redirectAttributes.addFlashAttribute("mensaje", "El producto se actualizó correctamente.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/productos";
        } catch (IllegalArgumentException ex) {
            result.reject("producto.error", ex.getMessage());
            model.addAttribute("productoId", id);
            model.addAttribute("titulo", "Editar producto");
            cargarOpciones(model);
            return "productos/formulario";
        }
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productoService.desactivar(id);
            redirectAttributes.addFlashAttribute("mensaje", "El producto se desactivó correctamente.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensaje", ex.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        return "redirect:/productos";
    }

    private void cargarOpciones(Model model) {
        model.addAttribute("categorias", productoService.listarCategorias());
        model.addAttribute("proveedores", productoService.listarProveedores());
    }
}
