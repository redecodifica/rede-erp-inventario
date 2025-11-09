package com.rede.inventario.service;

import com.rede.inventario.dto.reporte.*;
import com.rede.inventario.entity.Almacen;
import com.rede.inventario.entity.MovimientoInventario;
import com.rede.inventario.entity.Producto;
import com.rede.inventario.entity.Stock;
import com.rede.inventario.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReporteInventarioService {

    private final StockRepository stockRepository;
    private final ProductoRepository productoRepository;
    private final AlmacenRepository almacenRepository;
    private final MovimientoInventarioRepository movimientoInventarioRepository;
    private final KardexRepository kardexRepository;

    /**
     * Obtiene el dashboard principal con todos los KPIs
     */
    @Transactional(readOnly = true)
    public DashboardInventarioDTO obtenerDashboard(Long empresaId) {
        log.info("Generando dashboard de inventario para empresa: {}", empresaId);

        // Obtener stocks filtrados por empresa directamente
        List<Stock> todosLosStocks = stockRepository.findByEmpresaId(empresaId);

        // Calcular KPIs principales
        BigDecimal valorTotal = calcularValorTotalInventario(todosLosStocks);
        int totalProductos = (int) todosLosStocks.stream()
            .map(Stock::getProductoId)
            .distinct()
            .count();
        int productosConStock = (int) todosLosStocks.stream()
            .filter(s -> s.getCantidadFisica().compareTo(BigDecimal.ZERO) > 0)
            .map(Stock::getProductoId)
            .distinct()
            .count();
        int productosSinStock = totalProductos - productosConStock;

        // Obtener análisis detallados
        List<ProductoStockBajoDTO> stocksBajos = obtenerProductosStockBajo(empresaId);
        List<ProductoTopMovimientosDTO> topProductos = obtenerTopProductosMasMovidos(empresaId, 10);
        List<ProductoSinMovimientoDTO> sinMovimiento = obtenerProductosSinMovimiento(empresaId, 30);
        List<ValorInventarioPorAlmacenDTO> valorPorAlmacen = obtenerValorPorAlmacen(empresaId);

        return DashboardInventarioDTO.builder()
            .valorTotalInventario(valorTotal)
            .totalProductos(totalProductos)
            .productosConStock(productosConStock)
            .productosSinStock(productosSinStock)
            .cantidadProductosStockBajo(stocksBajos.size())
            .productosStockBajo(stocksBajos)
            .topProductosMasMovidos(topProductos)
            .productosSinMovimiento(sinMovimiento)
            .valorPorAlmacen(valorPorAlmacen)
            .build();
    }

    /**
     * Calcula el valor total del inventario
     */
    private BigDecimal calcularValorTotalInventario(List<Stock> stocks) {
        return stocks.stream()
            .map(stock -> {
                BigDecimal costo = stock.getCostoUnitario();
                
                // Si el stock no tiene costo, buscar el costo del producto
                if (costo == null || costo.compareTo(BigDecimal.ZERO) == 0) {
                    Producto producto = productoRepository.findById(stock.getProductoId()).orElse(null);
                    if (producto != null && producto.getPrecioCompra() != null) {
                        costo = producto.getPrecioCompra();
                    } else {
                        costo = BigDecimal.ZERO;
                    }
                }
                
                return stock.getCantidadFisica().multiply(costo);
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Obtiene productos con stock bajo o crítico
     */
    @Transactional(readOnly = true)
    public List<ProductoStockBajoDTO> obtenerProductosStockBajo(Long empresaId) {
        log.info("Obteniendo productos con stock bajo para empresa: {}", empresaId);

        // Obtener stocks filtrados por empresa
        List<Stock> stocks = stockRepository.findByEmpresaId(empresaId);
        List<ProductoStockBajoDTO> resultado = new ArrayList<>();

        for (Stock stock : stocks) {
            Producto producto = productoRepository.findById(stock.getProductoId()).orElse(null);
            if (producto == null) {
                continue;
            }

            // Solo considerar si tiene stock mínimo configurado
            if (producto.getStockMinimo() == null || producto.getStockMinimo().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            // Verificar si está por debajo del stock mínimo
            if (stock.getCantidadFisica().compareTo(producto.getStockMinimo()) < 0) {
                Almacen almacen = almacenRepository.findById(stock.getAlmacenId()).orElse(null);
                
                BigDecimal faltante = producto.getStockMinimo().subtract(stock.getCantidadFisica());
                String nivel = determinarNivelStock(stock, producto);

                ProductoStockBajoDTO dto = ProductoStockBajoDTO.builder()
                    .productoId(producto.getId())
                    .productoNombre(producto.getNombre())
                    .productoSku(producto.getSku())
                    .almacenId(stock.getAlmacenId())
                    .almacenNombre(almacen != null ? almacen.getNombre() : "N/A")
                    .cantidadActual(stock.getCantidadFisica())
                    .stockMinimo(producto.getStockMinimo())
                    .stockMaximo(producto.getStockMaximo())
                    .faltante(faltante)
                    .nivel(nivel)
                    .build();

                resultado.add(dto);
            }
        }

        // Ordenar por nivel (CRITICO primero) y luego por faltante
        resultado.sort(Comparator
            .comparing(ProductoStockBajoDTO::getNivel)
            .thenComparing(ProductoStockBajoDTO::getFaltante, Comparator.reverseOrder()));

        return resultado;
    }

    /**
     * Determina el nivel de criticidad del stock
     */
    private String determinarNivelStock(Stock stock, Producto producto) {
        if (stock.getCantidadFisica().compareTo(BigDecimal.ZERO) == 0) {
            return "CRITICO";
        }
        
        BigDecimal porcentaje = stock.getCantidadFisica()
            .divide(producto.getStockMinimo(), 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));

        if (porcentaje.compareTo(BigDecimal.valueOf(25)) <= 0) {
            return "CRITICO";
        } else if (porcentaje.compareTo(BigDecimal.valueOf(50)) <= 0) {
            return "BAJO";
        }
        return "NORMAL";
    }

    /**
     * Obtiene los productos más movidos
     */
    @Transactional(readOnly = true)
    public List<ProductoTopMovimientosDTO> obtenerTopProductosMasMovidos(Long empresaId, int limit) {
        log.info("Obteniendo top {} productos más movidos para empresa: {}", limit, empresaId);

        LocalDateTime hace90Dias = LocalDateTime.now().minusDays(90);
        List<MovimientoInventario> movimientos = movimientoInventarioRepository
            .findByFechaMovimientoAfter(hace90Dias);

        // Agrupar por producto
        Map<Long, List<MovimientoInventario>> movimientosPorProducto = movimientos.stream()
            .collect(Collectors.groupingBy(MovimientoInventario::getProductoId));

        List<ProductoTopMovimientosDTO> resultado = new ArrayList<>();

        for (Map.Entry<Long, List<MovimientoInventario>> entry : movimientosPorProducto.entrySet()) {
            Long productoId = entry.getKey();
            List<MovimientoInventario> movs = entry.getValue();

            Producto producto = productoRepository.findById(productoId).orElse(null);
            if (producto == null || !producto.getEmpresaId().equals(empresaId)) {
                continue;
            }

            BigDecimal cantidadTotal = movs.stream()
                .map(MovimientoInventario::getCantidad)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal valorTotal = movs.stream()
                .map(m -> m.getCantidad().multiply(m.getCostoUnitario() != null ? m.getCostoUnitario() : BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Tipo de movimiento más frecuente
            String tipoPrincipal = movs.stream()
                .collect(Collectors.groupingBy(
                    m -> m.getTipoMovimiento().name(), 
                    Collectors.counting()
                ))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");

            ProductoTopMovimientosDTO dto = ProductoTopMovimientosDTO.builder()
                .productoId(productoId)
                .productoNombre(producto.getNombre())
                .productoSku(producto.getSku())
                .totalMovimientos((long) movs.size())
                .cantidadTotalMovida(cantidadTotal)
                .valorTotalMovimientos(valorTotal)
                .tipoMovimientoPrincipal(tipoPrincipal)
                .build();

            resultado.add(dto);
        }

        // Ordenar por total de movimientos y limitar
        return resultado.stream()
            .sorted(Comparator.comparing(ProductoTopMovimientosDTO::getTotalMovimientos).reversed())
            .limit(limit)
            .collect(Collectors.toList());
    }

    /**
     * Obtiene productos sin movimiento en X días
     */
    @Transactional(readOnly = true)
    public List<ProductoSinMovimientoDTO> obtenerProductosSinMovimiento(Long empresaId, int dias) {
        log.info("Obteniendo productos sin movimiento en {} días para empresa: {}", dias, empresaId);

        LocalDateTime fechaLimite = LocalDateTime.now().minusDays(dias);
        List<Stock> stocks = stockRepository.findByEmpresaId(empresaId);
        List<ProductoSinMovimientoDTO> resultado = new ArrayList<>();

        for (Stock stock : stocks) {
            Producto producto = productoRepository.findById(stock.getProductoId()).orElse(null);
            if (producto == null) {
                continue;
            }

            // Solo productos con stock actual
            if (stock.getCantidadFisica().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            // Buscar último movimiento del producto en ese almacén
            List<MovimientoInventario> movimientos = movimientoInventarioRepository.findAll()
                .stream()
                .filter(m -> m.getProductoId().equals(stock.getProductoId()) && 
                            m.getAlmacenOrigenId().equals(stock.getAlmacenId()))
                .sorted(Comparator.comparing(MovimientoInventario::getFechaMovimiento).reversed())
                .collect(Collectors.toList());

            LocalDateTime ultimoMovimiento = movimientos.isEmpty() 
                ? stock.getFechaUltimaActualizacion() 
                : movimientos.get(0).getFechaMovimiento();

            // Verificar si está sin movimiento
            if (ultimoMovimiento.isBefore(fechaLimite)) {
                Almacen almacen = almacenRepository.findById(stock.getAlmacenId()).orElse(null);
                
                long diasSinMov = ChronoUnit.DAYS.between(ultimoMovimiento, LocalDateTime.now());
                BigDecimal valorStock = stock.getCantidadFisica()
                    .multiply(stock.getCostoUnitario() != null ? stock.getCostoUnitario() : BigDecimal.ZERO);

                ProductoSinMovimientoDTO dto = ProductoSinMovimientoDTO.builder()
                    .productoId(producto.getId())
                    .productoNombre(producto.getNombre())
                    .productoSku(producto.getSku())
                    .almacenId(stock.getAlmacenId())
                    .almacenNombre(almacen != null ? almacen.getNombre() : "N/A")
                    .cantidadActual(stock.getCantidadFisica())
                    .valorStock(valorStock)
                    .ultimoMovimiento(ultimoMovimiento)
                    .diasSinMovimiento((int) diasSinMov)
                    .build();

                resultado.add(dto);
            }
        }

        // Ordenar por días sin movimiento (mayor a menor)
        resultado.sort(Comparator.comparing(ProductoSinMovimientoDTO::getDiasSinMovimiento).reversed());

        return resultado;
    }

    /**
     * Obtiene el valor del inventario agrupado por almacén
     */
    @Transactional(readOnly = true)
    public List<ValorInventarioPorAlmacenDTO> obtenerValorPorAlmacen(Long empresaId) {
        log.info("Obteniendo valor de inventario por almacén para empresa: {}", empresaId);

        // Obtener stocks filtrados por empresa
        List<Stock> stocks = stockRepository.findByEmpresaId(empresaId);
        
        // Agrupar por almacén
        Map<Long, List<Stock>> stocksPorAlmacen = stocks.stream()
            .collect(Collectors.groupingBy(Stock::getAlmacenId));

        List<ValorInventarioPorAlmacenDTO> resultado = new ArrayList<>();

        for (Map.Entry<Long, List<Stock>> entry : stocksPorAlmacen.entrySet()) {
            Long almacenId = entry.getKey();
            List<Stock> stocksAlmacen = entry.getValue();

            Almacen almacen = almacenRepository.findById(almacenId).orElse(null);
            if (almacen == null) continue;

            BigDecimal valorTotal = stocksAlmacen.stream()
                .map(s -> {
                    BigDecimal costo = s.getCostoUnitario();
                    
                    // Si el stock no tiene costo, buscar el costo del producto
                    if (costo == null || costo.compareTo(BigDecimal.ZERO) == 0) {
                        Producto producto = productoRepository.findById(s.getProductoId()).orElse(null);
                        if (producto != null && producto.getPrecioCompra() != null) {
                            costo = producto.getPrecioCompra();
                        } else {
                            costo = BigDecimal.ZERO;
                        }
                    }
                    
                    return s.getCantidadFisica().multiply(costo);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal cantidadFisica = stocksAlmacen.stream()
                .map(Stock::getCantidadFisica)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal cantidadDisponible = stocksAlmacen.stream()
                .map(Stock::getCantidadDisponible)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal cantidadReservada = stocksAlmacen.stream()
                .map(Stock::getCantidadReservada)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            ValorInventarioPorAlmacenDTO dto = ValorInventarioPorAlmacenDTO.builder()
                .almacenId(almacenId)
                .almacenNombre(almacen.getNombre())
                .totalProductos(stocksAlmacen.size())
                .valorTotal(valorTotal)
                .cantidadTotalFisica(cantidadFisica)
                .cantidadTotalDisponible(cantidadDisponible)
                .cantidadTotalReservada(cantidadReservada)
                .build();

            resultado.add(dto);
        }

        // Ordenar por valor total (mayor a menor)
        resultado.sort(Comparator.comparing(ValorInventarioPorAlmacenDTO::getValorTotal).reversed());

        return resultado;
    }

    /**
     * Calcula la rotación de inventario
     */
    @Transactional(readOnly = true)
    public List<RotacionInventarioDTO> calcularRotacionInventario(Long empresaId) {
        log.info("Calculando rotación de inventario para empresa: {}", empresaId);

        LocalDateTime hace1Ano = LocalDateTime.now().minusYears(1);
        List<MovimientoInventario> movimientos = movimientoInventarioRepository
            .findByFechaMovimientoAfter(hace1Ano);

        // Agrupar por producto
        Map<Long, List<MovimientoInventario>> movimientosPorProducto = movimientos.stream()
            .filter(m -> m.getTipoMovimiento() == MovimientoInventario.TipoMovimiento.SALIDA)
            .collect(Collectors.groupingBy(MovimientoInventario::getProductoId));

        List<RotacionInventarioDTO> resultado = new ArrayList<>();

        for (Map.Entry<Long, List<MovimientoInventario>> entry : movimientosPorProducto.entrySet()) {
            Long productoId = entry.getKey();
            List<MovimientoInventario> salidas = entry.getValue();

            Producto producto = productoRepository.findById(productoId).orElse(null);
            if (producto == null || !producto.getEmpresaId().equals(empresaId)) {
                continue;
            }

            // Calcular costo de ventas anual
            BigDecimal costoVentasAnual = salidas.stream()
                .map(m -> m.getCantidad().multiply(m.getCostoUnitario() != null ? m.getCostoUnitario() : BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Obtener stock actual
            List<Stock> stocks = stockRepository.findByProductoId(productoId);
            BigDecimal valorPromedioInventario = stocks.stream()
                .map(s -> s.getCantidadFisica().multiply(
                    s.getCostoUnitario() != null ? s.getCostoUnitario() : BigDecimal.ZERO
                ))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (valorPromedioInventario.compareTo(BigDecimal.ZERO) == 0) {
                continue; // Evitar división por cero
            }

            // Calcular índice de rotación
            BigDecimal indiceRotacion = costoVentasAnual
                .divide(valorPromedioInventario, 2, RoundingMode.HALF_UP);

            // Calcular días promedio
            int diasPromedio = indiceRotacion.compareTo(BigDecimal.ZERO) > 0
                ? BigDecimal.valueOf(365)
                    .divide(indiceRotacion, 0, RoundingMode.HALF_UP)
                    .intValue()
                : 0;

            // Clasificar
            String clasificacion = clasificarRotacion(indiceRotacion);

            RotacionInventarioDTO dto = RotacionInventarioDTO.builder()
                .productoId(productoId)
                .productoNombre(producto.getNombre())
                .productoSku(producto.getSku())
                .costoVentasAnual(costoVentasAnual)
                .valorPromedioInventario(valorPromedioInventario)
                .indiceRotacion(indiceRotacion)
                .diasPromedioCobro(diasPromedio)
                .clasificacion(clasificacion)
                .build();

            resultado.add(dto);
        }

        // Ordenar por índice de rotación (mayor a menor)
        resultado.sort(Comparator.comparing(RotacionInventarioDTO::getIndiceRotacion).reversed());

        return resultado;
    }

    /**
     * Clasifica la rotación del inventario
     */
    private String clasificarRotacion(BigDecimal indiceRotacion) {
        if (indiceRotacion.compareTo(BigDecimal.valueOf(6)) >= 0) {
            return "RAPIDA";
        } else if (indiceRotacion.compareTo(BigDecimal.valueOf(3)) >= 0) {
            return "MEDIA";
        }
        return "LENTA";
    }
}
