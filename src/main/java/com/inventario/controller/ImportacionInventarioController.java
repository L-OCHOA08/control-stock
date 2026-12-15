package com.inventario.controller;

import com.inventario.dto.FilaImportacionInventario;
import com.inventario.repository.DepositoRepository;
import com.inventario.service.ImportacionInventarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import java.io.IOException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/productos/importar")
public class ImportacionInventarioController {
    private static final String SESSION_KEY="vistaPreviaImportacionInventario";
    private final ImportacionInventarioService importador;
    private final DepositoRepository depositos;
    public ImportacionInventarioController(ImportacionInventarioService i, DepositoRepository d){importador=i;depositos=d;}

    @GetMapping
    public String formulario(Model model){model.addAttribute("depositos",depositos.findByActivoTrueOrderByNombreAsc());return "productos/importar";}

    @GetMapping("/plantilla")
    public void descargarPlantilla(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=plantilla-inventario.xlsx");
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Inventario");
            String[] headers = {"SKU", "descripcion", "codigoBarras", "precio", "costo", "categoria", "proveedor", "cantidad", "stockMinimo"};
            Row header = sheet.createRow(0);
            CellStyle style = wb.createCellStyle(); style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex()); style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            for (int i=0; i<headers.length; i++) { Cell cell=header.createCell(i); cell.setCellValue(headers[i]); cell.setCellStyle(style); sheet.setColumnWidth(i, 5200); }
            Row example=sheet.createRow(1);
            String[] values={"PROD-001", "Producto de ejemplo", "7790000000000", "15000.00", "9000.00", "Accesorios", "Proveedor Ejemplo", "10", "2"};
            for(int i=0;i<values.length;i++) example.createCell(i).setCellValue(values[i]);
            wb.write(response.getOutputStream());
        }
    }

    @PostMapping("/previsualizar")
    public String previsualizar(@RequestParam("archivo") MultipartFile archivo, HttpSession session, Model model, RedirectAttributes flash){
        try {
            List<FilaImportacionInventario> filas=importador.analizar(archivo);
            session.setAttribute(SESSION_KEY,filas);
            model.addAttribute("filas",filas); model.addAttribute("depositos",depositos.findByActivoTrueOrderByNombreAsc());
            model.addAttribute("cantidadErrores",filas.stream().filter(f->f.getError()!=null).count());
            return "productos/importar-vista-previa";
        } catch(IllegalArgumentException ex){flash.addFlashAttribute("mensaje",ex.getMessage());flash.addFlashAttribute("tipoMensaje","error");return "redirect:/productos/importar";}
    }

    @PostMapping("/confirmar")
    public String confirmar(@RequestParam(required=false) Long depositoId, HttpSession session, RedirectAttributes flash){
        @SuppressWarnings("unchecked") List<FilaImportacionInventario> filas=(List<FilaImportacionInventario>)session.getAttribute(SESSION_KEY);
        if(filas==null){flash.addFlashAttribute("mensaje","La vista previa venció. Volvé a cargar el archivo.");flash.addFlashAttribute("tipoMensaje","error");return "redirect:/productos/importar";}
        try {
            long errores=filas.stream().filter(f->f.getError()!=null && !f.getError().isBlank()).count();
            if(errores>0) throw new IllegalArgumentException("El archivo contiene "+errores+" fila(s) con errores. Corregí el Excel y volvé a cargarlo.");
            int total=importador.importar(filas,depositoId); session.removeAttribute(SESSION_KEY);
            flash.addFlashAttribute("mensaje","Importación completada: "+total+" producto(s) procesado(s).");flash.addFlashAttribute("tipoMensaje","success");
        } catch(IllegalArgumentException ex){flash.addFlashAttribute("mensaje",ex.getMessage());flash.addFlashAttribute("tipoMensaje","error");}
        return "redirect:/productos";
    }
}
