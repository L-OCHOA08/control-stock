package com.inventario.service;

import com.inventario.audit.Auditable;
import com.inventario.dto.GastoForm;
import com.inventario.model.Gasto;
import com.inventario.repository.GastoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GastoService {
    private final GastoRepository gastos;
    private final CajaService caja;
    public GastoService(GastoRepository gastos, CajaService caja) { this.gastos=gastos; this.caja=caja; }

    @Transactional(readOnly=true)
    public List<Gasto> listar(LocalDate desde, LocalDate hasta) { return listar(desde, hasta, null); }

    @Transactional(readOnly=true)
    public List<Gasto> listar(LocalDate desde, LocalDate hasta, String categoria) {
        if ((desde==null) != (hasta==null)) throw new IllegalArgumentException("Completá ambas fechas para aplicar el filtro.");
        if (desde!=null && desde.isAfter(hasta)) throw new IllegalArgumentException("La fecha desde no puede ser posterior a la fecha hasta.");
        String cat = categoria == null || categoria.isBlank() ? null : categoria.trim();
        if (cat != null && desde != null) return gastos.findByCategoriaAndFechaBetweenOrderByFechaDescIdDesc(cat, desde, hasta);
        if (cat != null) return gastos.findByCategoriaOrderByFechaDescIdDesc(cat);
        if (desde != null) return gastos.findByFechaBetweenOrderByFechaDescIdDesc(desde,hasta);
        return gastos.findAllByOrderByFechaDescIdDesc();
    }

    @Transactional(readOnly=true)
    public List<String> categorias() { return gastos.findDistinctCategorias(); }
    @Transactional(readOnly=true)
    public Gasto buscar(Long id) { return gastos.findById(id).orElseThrow(()->new IllegalArgumentException("El gasto solicitado no existe.")); }
    @Transactional
    @Auditable(accion="REGISTRAR_GASTO", entidad="GASTOS", detalle="Registro de un gasto operativo")
    public Gasto crear(GastoForm f, String usuario) {
        validar(f);
        Gasto gasto=gastos.save(new Gasto(f.getCategoria(),f.getDescripcion(),f.getImporte(),f.getFecha(),f.getMedioPago(),f.getComprobante(),f.getObservaciones()));
        caja.registrarAutomatico(usuario,"GASTO",gasto.getId(),com.inventario.model.TipoCajaMovimiento.EGRESO,
                "Gasto: "+gasto.getDescripcion(),gasto.getImporte(),gasto.getMedioPago());
        return gasto;
    }
    @Transactional(readOnly=true)
    public BigDecimal total(LocalDate d, LocalDate h) { return listar(d,h).stream().map(Gasto::getImporte).reduce(BigDecimal.ZERO,BigDecimal::add); }
    @Transactional(readOnly=true)
    public Map<String,BigDecimal> totalesPorCategoria(LocalDate d, LocalDate h) {
        return listar(d,h).stream().collect(Collectors.groupingBy(Gasto::getCategoria,LinkedHashMap::new,
                Collectors.mapping(Gasto::getImporte,Collectors.reducing(BigDecimal.ZERO,BigDecimal::add))));
    }
    private void validar(GastoForm f) {
        if(f.getCategoria()==null || f.getCategoria().isBlank() || f.getCategoria().trim().length()>60) throw new IllegalArgumentException("Ingresá una categoría de hasta 60 caracteres.");
        if(f.getDescripcion()==null || f.getDescripcion().isBlank() || f.getDescripcion().trim().length()>180) throw new IllegalArgumentException("Ingresá una descripción de hasta 180 caracteres.");
        if(f.getImporte()==null || f.getImporte().signum()<=0 || f.getImporte().scale()>2) throw new IllegalArgumentException("El importe debe ser mayor que cero y tener hasta dos decimales.");
        if(f.getFecha()==null) throw new IllegalArgumentException("Seleccioná la fecha del gasto.");
        if(f.getFecha().isAfter(LocalDate.now())) throw new IllegalArgumentException("La fecha del gasto no puede ser futura.");
        if(f.getMedioPago()==null || f.getMedioPago().isBlank() || f.getMedioPago().trim().length()>30) throw new IllegalArgumentException("Seleccioná un medio de pago válido.");
        if(f.getComprobante()!=null && f.getComprobante().trim().length()>100) throw new IllegalArgumentException("El comprobante no puede superar los 100 caracteres.");
        if(f.getObservaciones()!=null && f.getObservaciones().trim().length()>500) throw new IllegalArgumentException("Las observaciones no pueden superar los 500 caracteres.");
    }
}
