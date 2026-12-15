package com.inventario.controller;

import com.inventario.dto.DepositoForm;
import com.inventario.service.DepositoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/depositos")
public class DepositoController {
    private final DepositoService service;
    public DepositoController(DepositoService service){this.service=service;}

    @GetMapping public String listar(Model model){model.addAttribute("depositos",service.listarActivos()); return "depositos/lista";}
    @GetMapping("/inactivos") public String inactivos(Model model){model.addAttribute("depositos",service.listarInactivos()); return "depositos/inactivos";}
    @GetMapping("/nuevo") public String nuevo(Model model){model.addAttribute("form",new DepositoForm()); model.addAttribute("titulo","Nuevo depósito"); return "depositos/formulario";}
    @PostMapping public String crear(@Valid @ModelAttribute("form") DepositoForm form, BindingResult result, Model model, RedirectAttributes flash){
        if(result.hasErrors()){model.addAttribute("titulo","Nuevo depósito");return "depositos/formulario";}
        try{service.crear(form); flash.addFlashAttribute("mensaje","Depósito creado correctamente."); flash.addFlashAttribute("tipoMensaje","success"); return "redirect:/depositos";}
        catch(IllegalArgumentException ex){result.reject("deposito.error",ex.getMessage());model.addAttribute("titulo","Nuevo depósito");return "depositos/formulario";}
    }
    @GetMapping("/{id}/editar") public String editar(@PathVariable Long id,Model model){var d=service.buscar(id);model.addAttribute("form",service.convertirAForm(d));model.addAttribute("depositoId",id);model.addAttribute("titulo","Editar depósito");return "depositos/formulario";}
    @PostMapping("/{id}") public String actualizar(@PathVariable Long id,@Valid @ModelAttribute("form") DepositoForm form,BindingResult result,Model model,RedirectAttributes flash){
        if(result.hasErrors()){model.addAttribute("depositoId",id);model.addAttribute("titulo","Editar depósito");return "depositos/formulario";}
        try{service.actualizar(id,form);flash.addFlashAttribute("mensaje","Depósito actualizado correctamente.");flash.addFlashAttribute("tipoMensaje","success");return "redirect:/depositos";}
        catch(IllegalArgumentException ex){result.reject("deposito.error",ex.getMessage());model.addAttribute("depositoId",id);model.addAttribute("titulo","Editar depósito");return "depositos/formulario";}
    }
    @PostMapping("/{id}/desactivar") public String desactivar(@PathVariable Long id,RedirectAttributes flash){service.desactivar(id);flash.addFlashAttribute("mensaje","Depósito desactivado.");flash.addFlashAttribute("tipoMensaje","success");return "redirect:/depositos";}
    @PostMapping("/{id}/reactivar") public String reactivar(@PathVariable Long id,RedirectAttributes flash){service.reactivar(id);flash.addFlashAttribute("mensaje","Depósito reactivado.");flash.addFlashAttribute("tipoMensaje","success");return "redirect:/depositos/inactivos";}
}
