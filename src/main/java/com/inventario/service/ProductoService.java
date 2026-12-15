package com.inventario.service;

import com.inventario.dto.ProductoForm;
import com.inventario.model.Categoria;
import com.inventario.model.Producto;
import com.inventario.model.Proveedor;
import com.inventario.repository.CategoriaRepository;
import com.inventario.repository.ProductoRepository;
import com.inventario.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final ProveedorRepository proveedores;

    public ProductoService(ProductoRepository productos,
                           CategoriaRepository categorias,
                           ProveedorRepository proveedores) {
        this.productos = productos;
        this.categorias = categorias;
        this.proveedores = proveedores;
    }

    @Transactional(readOnly = true)
    public List<Producto> listarActivos(String termino) {
        String filtro = (termino == null || termino.isBlank())
                ? null : termino.trim().toLowerCase(Locale.ROOT);
        return productos.buscarActivos(filtro);
    }

    @Transactional(readOnly = true)
    public List<Producto> listarInactivos(String termino) {
        String filtro = (termino == null || termino.isBlank())
                ? null : termino.trim().toLowerCase(Locale.ROOT);
        return productos.buscarInactivos(filtro);
    }

    @Transactional(readOnly = true)
    public Producto buscarPorId(Long id) {
        return productos.buscarPorIdConRelaciones(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el producto solicitado."));
    }

    @com.inventario.audit.Auditable(accion = "CREAR", entidad = "PRODUCTO", detalle = "Alta de producto")
    public Producto crear(ProductoForm form) {
        String sku = form.getSku().trim();
        String codigo = normalizar(form.getCodigoBarras());

        if (productos.existsBySku(sku)) {
            throw new IllegalArgumentException("Ya existe un producto con ese SKU.");
        }
        if (codigo != null && productos.existsByCodigoBarras(codigo)) {
            throw new IllegalArgumentException("Ya existe un producto con ese código de barras.");
        }

        Producto producto = new Producto(
                sku, codigo, form.getDescripcion().trim(),
                form.getPrecio(), form.getCosto()
        );

        producto.actualizarDatos(
                sku, codigo, form.getDescripcion().trim(),
                form.getPrecio(), form.getCosto(),
                buscarCategoria(form.getCategoriaId()),
                buscarProveedor(form.getProveedorId())
        );

        return productos.save(producto);
    }

    @com.inventario.audit.Auditable(accion = "MODIFICAR", entidad = "PRODUCTO", detalle = "Actualización de datos del producto")
    public Producto actualizar(Long id, ProductoForm form) {
        Producto producto = buscarPorId(id);
        String sku = form.getSku().trim();
        String codigo = normalizar(form.getCodigoBarras());

        if (productos.existsBySkuAndIdNot(sku, id)) {
            throw new IllegalArgumentException("Otro producto ya utiliza ese SKU.");
        }
        if (codigo != null && productos.existsByCodigoBarrasAndIdNot(codigo, id)) {
            throw new IllegalArgumentException("Otro producto ya utiliza ese código de barras.");
        }

        producto.actualizarDatos(
                sku, codigo, form.getDescripcion().trim(),
                form.getPrecio(), form.getCosto(),
                buscarCategoria(form.getCategoriaId()),
                buscarProveedor(form.getProveedorId())
        );

        return productos.save(producto);
    }

    @com.inventario.audit.Auditable(accion = "DESACTIVAR", entidad = "PRODUCTO", detalle = "Desactivación lógica del producto")
    public void desactivar(Long id) {
        Producto producto = buscarPorId(id);
        producto.desactivar();
        productos.save(producto);
    }

    @com.inventario.audit.Auditable(accion = "REACTIVAR", entidad = "PRODUCTO", detalle = "Reactivación del producto")
    public void reactivar(Long id) {
        Producto producto = buscarPorId(id);
        producto.reactivar();
        productos.save(producto);
    }

    @Transactional(readOnly = true)
    public ProductoForm convertirAForm(Producto producto) {
        ProductoForm form = new ProductoForm();
        form.setSku(producto.getSku());
        form.setCodigoBarras(producto.getCodigoBarras());
        form.setDescripcion(producto.getDescripcion());
        form.setPrecio(producto.getPrecio());
        form.setCosto(producto.getCosto());
        form.setCategoriaId(producto.getCategoria() != null ? producto.getCategoria().getId() : null);
        form.setProveedorId(producto.getProveedor() != null ? producto.getProveedor().getId() : null);
        return form;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categorias.findByActivoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Proveedor> listarProveedores() {
        return proveedores.findByActivoTrueOrderByRazonSocialAsc();
    }

    private Categoria buscarCategoria(Long id) {
        if (id == null) return null;
        return categorias.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La categoría seleccionada no existe."));
    }

    private Proveedor buscarProveedor(Long id) {
        if (id == null) return null;
        return proveedores.findById(id)
                .filter(Proveedor::isActivo)
                .orElseThrow(() -> new IllegalArgumentException("El proveedor seleccionado no existe o está inactivo."));
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
