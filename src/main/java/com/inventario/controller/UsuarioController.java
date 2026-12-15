package com.inventario.controller;

import com.inventario.dto.UsuarioForm;
import com.inventario.model.Rol;
import com.inventario.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Arrays;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) { this.service = service; }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", service.listar());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        prepararFormulario(model, new UsuarioForm(), null);
        return "usuarios/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("usuarioForm") UsuarioForm form,
                        BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepararFormulario(model, form, null);
            return "usuarios/formulario";
        }
        try {
            service.crear(form);
            redirect.addFlashAttribute("mensaje", "Usuario creado correctamente.");
            redirect.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/usuarios";
        } catch (IllegalArgumentException ex) {
            result.reject("usuario.invalido", ex.getMessage());
            prepararFormulario(model, form, null);
            return "usuarios/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        prepararFormulario(model, service.convertirAForm(service.buscar(id)), id);
        return "usuarios/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("usuarioForm") UsuarioForm form,
                             BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepararFormulario(model, form, id);
            return "usuarios/formulario";
        }
        try {
            service.actualizar(id, form);
            redirect.addFlashAttribute("mensaje", "Usuario actualizado correctamente.");
            redirect.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/usuarios";
        } catch (IllegalArgumentException ex) {
            result.reject("usuario.invalido", ex.getMessage());
            prepararFormulario(model, form, id);
            return "usuarios/formulario";
        }
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.desactivar(id);
            redirect.addFlashAttribute("mensaje", "Usuario desactivado correctamente.");
            redirect.addFlashAttribute("tipoMensaje", "success");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("mensaje", ex.getMessage());
            redirect.addFlashAttribute("tipoMensaje", "error");
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/reactivar")
    public String reactivar(@PathVariable Long id, RedirectAttributes redirect) {
        service.reactivar(id);
        redirect.addFlashAttribute("mensaje", "Usuario reactivado correctamente.");
        redirect.addFlashAttribute("tipoMensaje", "success");
        return "redirect:/usuarios";
    }

    private void prepararFormulario(Model model, UsuarioForm form, Long id) {
        model.addAttribute("usuarioForm", form);
        model.addAttribute("usuarioId", id);
        model.addAttribute("rolesDisponibles", Arrays.asList(Rol.values()));
        model.addAttribute("titulo", id == null ? "Nuevo usuario" : "Editar usuario");
    }
}
