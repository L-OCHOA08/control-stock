package com.inventario.service;

import com.inventario.dto.FilaImportacionInventario;
import com.inventario.model.*;
import com.inventario.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;

@Service
public class ImportacionInventarioService {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final ProveedorRepository proveedores;
    private final DepositoRepository depositos;
    private final ExistenciaRepository existencias;
    private final MovimientoStockRepository movimientos;

    public ImportacionInventarioService(ProductoRepository p, CategoriaRepository c, ProveedorRepository pr,
            DepositoRepository d, ExistenciaRepository e, MovimientoStockRepository m) {
        productos=p; categorias=c; proveedores=pr; depositos=d; existencias=e; movimientos=m;
    }

    public List<FilaImportacionInventario> analizar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) throw new IllegalArgumentException("Seleccioná un archivo .xlsx.");
        String nombre=archivo.getOriginalFilename();
        if (nombre == null || !nombre.toLowerCase(Locale.ROOT).endsWith(".xlsx"))
            throw new IllegalArgumentException("El archivo debe tener formato .xlsx.");
        try (InputStream in=archivo.getInputStream(); Workbook wb=WorkbookFactory.create(in)) {
            Sheet sheet=wb.getSheetAt(0);
            if (sheet.getPhysicalNumberOfRows()<2) throw new IllegalArgumentException("La planilla no contiene filas de productos.");
            DataFormatter fmt=new DataFormatter(Locale.forLanguageTag("es-AR"));
            Row encabezado=sheet.getRow(sheet.getFirstRowNum());
            Map<String,Integer> cols=new HashMap<>();
            for(int c=0;c<encabezado.getLastCellNum();c++) cols.put(normalizar(fmt.formatCellValue(encabezado.getCell(c))),c);
            for(String requerido:List.of("sku","descripcion","precio","costo"))
                if(!cols.containsKey(requerido)) throw new IllegalArgumentException("Falta la columna obligatoria: "+requerido+".");
            List<FilaImportacionInventario> resultado=new ArrayList<>(); Set<String> skus=new HashSet<>(); Set<String> codigos=new HashSet<>();
            for(int r=sheet.getFirstRowNum()+1;r<=sheet.getLastRowNum();r++) {
                Row row=sheet.getRow(r); if(row==null) continue;
                String sku=valor(row,cols,"sku",fmt); String desc=valor(row,cols,"descripcion",fmt);
                if(sku.isBlank() && desc.isBlank()) continue;
                FilaImportacionInventario f=new FilaImportacionInventario(); f.setNumeroFila(r+1);
                f.setSku(sku); f.setDescripcion(desc); f.setCodigoBarras(valor(row,cols,"codigobarras",fmt));
                f.setCategoria(valor(row,cols,"categoria",fmt)); f.setProveedor(valor(row,cols,"proveedor",fmt));
                try {
                    if(sku.isBlank()) throw new IllegalArgumentException("SKU obligatorio.");
                    if(sku.length()>60) throw new IllegalArgumentException("SKU supera 60 caracteres.");
                    if(desc.isBlank() || desc.length()>180) throw new IllegalArgumentException("Descripción obligatoria (máximo 180 caracteres).");
                    if(!skus.add(sku.toLowerCase(Locale.ROOT))) throw new IllegalArgumentException("SKU repetido dentro del archivo.");
                    if(!f.getCodigoBarras().isBlank() && f.getCodigoBarras().length()>80) throw new IllegalArgumentException("Código de barras supera 80 caracteres.");
                    if(!f.getCodigoBarras().isBlank() && !codigos.add(f.getCodigoBarras().trim().toLowerCase(Locale.ROOT))) throw new IllegalArgumentException("Código de barras repetido dentro del archivo.");
                    f.setPrecio(decimal(valor(row,cols,"precio",fmt),true));
                    f.setCosto(decimal(valor(row,cols,"costo",fmt),true));
                    String cant=valor(row,cols,"cantidad",fmt); if(!cant.isBlank()) f.setCantidad(decimal(cant,false));
                    String minimo=valor(row,cols,"stockminimo",fmt); if(!minimo.isBlank()) f.setStockMinimo(decimal(minimo,false));
                    if(f.getCantidad()!=null && f.getCantidad().scale()>3) throw new IllegalArgumentException("Cantidad admite hasta 3 decimales.");
                    if(f.getStockMinimo()!=null && f.getStockMinimo().scale()>3) throw new IllegalArgumentException("Stock mínimo admite hasta 3 decimales.");
                } catch(Exception ex) { f.setError(ex.getMessage()); }
                resultado.add(f);
            }
            if(resultado.isEmpty()) throw new IllegalArgumentException("No se encontraron productos para importar.");
            return resultado;
        } catch(IllegalArgumentException ex){throw ex;} catch(Exception ex){throw new IllegalArgumentException("No se pudo leer el Excel. Verificá que sea un archivo .xlsx válido.");}
    }

    @Transactional
    @com.inventario.audit.Auditable(accion="IMPORTAR_INVENTARIO", entidad="INVENTARIO", detalle="Importación de productos y existencias desde Excel")
    public int importar(List<FilaImportacionInventario> filas, Long depositoId) {
        if(filas==null || filas.isEmpty()) throw new IllegalArgumentException("No hay datos para importar.");
        Deposito deposito=null;
        boolean incluyeStock=filas.stream().anyMatch(f->f.getCantidad()!=null);
        if(incluyeStock) deposito=depositos.findByIdAndActivoTrue(depositoId)
                .orElseThrow(()->new IllegalArgumentException("Seleccioná un depósito activo para importar las cantidades."));
        List<Categoria> cats=categorias.findByActivoTrueOrderByNombreAsc();
        List<Proveedor> provs=proveedores.findByActivoTrueOrderByRazonSocialAsc();
        int procesados=0;
        for(FilaImportacionInventario f:filas) {
            if(f.getError()!=null && !f.getError().isBlank()) throw new IllegalArgumentException("Fila "+f.getNumeroFila()+": "+f.getError());
            Categoria cat=null; Proveedor prov=null;
            if(f.getCategoria()!=null && !f.getCategoria().isBlank()) cat=cats.stream().filter(x->x.getNombre().equalsIgnoreCase(f.getCategoria().trim())).findFirst().orElseThrow(()->new IllegalArgumentException("Fila "+f.getNumeroFila()+": no existe la categoría '"+f.getCategoria()+"'."));
            if(f.getProveedor()!=null && !f.getProveedor().isBlank()) prov=provs.stream().filter(x->x.getRazonSocial().equalsIgnoreCase(f.getProveedor().trim())).findFirst().orElseThrow(()->new IllegalArgumentException("Fila "+f.getNumeroFila()+": no existe el proveedor '"+f.getProveedor()+"'."));
            String barcode=f.getCodigoBarras()==null || f.getCodigoBarras().isBlank()?null:f.getCodigoBarras().trim();
            Producto p=productos.findBySku(f.getSku().trim()).orElse(null);
            if(barcode!=null && productos.existsByCodigoBarrasAndIdNot(barcode,p==null?-1L:p.getId()))
                throw new IllegalArgumentException("Fila "+f.getNumeroFila()+": el código de barras ya pertenece a otro producto.");
            if(p==null) p=new Producto(f.getSku().trim(),barcode,f.getDescripcion().trim(),f.getPrecio(),f.getCosto());
            p.actualizarDatos(f.getSku().trim(),barcode,f.getDescripcion().trim(),f.getPrecio(),f.getCosto(),cat,prov);
            p=productos.save(p);
            if(f.getCantidad()!=null) {
                BigDecimal minimo=f.getStockMinimo()==null?BigDecimal.ZERO:f.getStockMinimo();
                Existencia ex=existencias.findByProductoIdAndDepositoId(p.getId(),deposito.getId()).orElse(null);
                if(ex==null) {
                    ex=existencias.save(new Existencia(p,deposito,f.getCantidad(),minimo));
                    if(f.getCantidad().signum()>0) movimientos.save(new MovimientoStock(p,deposito,TipoMovimiento.AJUSTE_POSITIVO,f.getCantidad(),f.getCantidad(),"Importación inicial desde Excel","IMPORT-EXCEL",null));
                } else {
                    BigDecimal diferencia=f.getCantidad().subtract(ex.getCantidad());
                    if(diferencia.signum()>0) { ex.sumar(diferencia); movimientos.save(new MovimientoStock(p,deposito,TipoMovimiento.AJUSTE_POSITIVO,diferencia,ex.getCantidad(),"Actualización de stock desde Excel","IMPORT-EXCEL",null)); }
                    else if(diferencia.signum()<0) { BigDecimal baja=diferencia.abs(); ex.restar(baja); movimientos.save(new MovimientoStock(p,deposito,TipoMovimiento.AJUSTE_NEGATIVO,baja,ex.getCantidad(),"Actualización de stock desde Excel","IMPORT-EXCEL",null)); }
                    if(f.getStockMinimo()!=null) ex.actualizarStockMinimo(minimo);
                }
            }
            procesados++;
        }
        return procesados;
    }

    private String valor(Row row,Map<String,Integer> cols,String nombre,DataFormatter fmt) {
        Integer i=cols.get(nombre); return i==null?"":fmt.formatCellValue(row.getCell(i)).trim();
    }
    private BigDecimal decimal(String valor,boolean dinero) {
        if(valor==null || valor.isBlank()) throw new IllegalArgumentException("Hay un valor numérico obligatorio vacío.");
        String s=valor.trim().replace("$","").replace(" ","");
        if(s.contains(",") && s.contains(".")) { if(s.lastIndexOf(',')>s.lastIndexOf('.')) s=s.replace(".","").replace(',','.'); else s=s.replace(",",""); }
        else if(s.contains(",")) s=s.replace(',','.');
        BigDecimal n=new BigDecimal(s);
        if(n.signum()<0) throw new IllegalArgumentException("Los valores no pueden ser negativos.");
        if(dinero && n.scale()>2) throw new IllegalArgumentException("Precio y costo admiten hasta 2 decimales.");
        return n;
    }
    private String normalizar(String s){return s==null?"":s.toLowerCase(Locale.ROOT).replace("_","").replace(" ","").trim();}
}
