package com.inventario.controller;

import com.inventario.dto.ExistenciaForm;
import com.inventario.repository.ProductoRepository;
import com.inventario.service.DepositoService;
import com.inventario.service.InventarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventario")
public class ExistenciaController {
    private final DepositoService depositos;
    private final InventarioService inventario;
    private final ProductoRepository productos;
    public ExistenciaController(DepositoService d, InventarioService i, ProductoRepository p){depositos=d;inventario=i;productos=p;}

    @GetMapping("/depositos/{depositoId}/existencias")
    public String listar(@PathVariable Long depositoId, Model model){
        var deposito=depositos.buscar(depositoId);
        model.addAttribute("deposito",deposito);
        model.addAttribute("existencias",inventario.listarExistencias(depositoId));
        return "inventario/existencias";
    }
    @GetMapping("/depositos/{depositoId}/existencias/nueva")
    public String nueva(@PathVariable Long depositoId,Model model){
        depositos.buscar(depositoId);
        model.addAttribute("depositoId",depositoId);model.addAttribute("form",new ExistenciaForm());
        model.addAttribute("productos",productos.buscarActivos(null));
        return "inventario/existencia-formulario";
    }
    @PostMapping("/depositos/{depositoId}/existencias")
    public String crear(@PathVariable Long depositoId,@Valid @ModelAttribute("form") ExistenciaForm form,BindingResult result,Model model,RedirectAttributes flash){
        if(result.hasErrors()){
            model.addAttribute("depositoId",depositoId);model.addAttribute("productos",productos.buscarActivos(null));
            return "inventario/existencia-formulario";
        }
        try{
            inventario.crearExistenciaInicial(form.getProductoId(),depositoId,form.getCantidadInicial(),form.getStockMinimo());
            flash.addFlashAttribute("mensaje","Existencia inicial registrada correctamente.");flash.addFlashAttribute("tipoMensaje","success");
            return "redirect:/inventario/depositos/"+depositoId+"/existencias";
        }catch(IllegalArgumentException ex){
            result.reject("existencia.error",ex.getMessage());model.addAttribute("depositoId",depositoId);model.addAttribute("productos",productos.buscarActivos(null));
            return "inventario/existencia-formulario";
        }
    }
}
