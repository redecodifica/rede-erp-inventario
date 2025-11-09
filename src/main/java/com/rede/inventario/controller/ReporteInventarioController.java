package com.rede.inventario.controller;

import com.rede.inventario.dto.reporte.*;
import com.rede.inventario.service.ReporteInventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para reportes e indicadores de inventario
 * 
 * @author Rede ERP
 */
@Slf4j
@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes de Inventario", description = "APIs para reportes, KPIs y análisis de inventario")
public class ReporteInventarioController {

    private final ReporteInventarioService reporteService;

    /**
     * GET /reportes/dashboard?empresaId=1
     * 
     * Obtiene el dashboard principal con todos los KPIs e indicadores
     */
    @Operation(summary = "Obtener dashboard de inventario")
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardInventarioDTO> obtenerDashboard(
            @Parameter(description = "ID de la empresa")
            @RequestParam Long empresaId
    ) {
        log.info("GET /reportes/dashboard - empresaId: {}", empresaId);
        DashboardInventarioDTO dashboard = reporteService.obtenerDashboard(empresaId);
        return ResponseEntity.ok(dashboard);
    }

    /**
     * GET /api/inventario/reportes/stock-bajo?empresaId=1
     * 
     * Obtiene lista de productos con stock bajo o crítico
     */
    @Operation(summary = "Obtener productos con stock bajo")
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<ProductoStockBajoDTO>> obtenerProductosStockBajo(
            @Parameter(description = "ID de la empresa")
            @RequestParam Long empresaId
    ) {
        log.info("GET /api/inventario/reportes/stock-bajo - empresaId: {}", empresaId);
        List<ProductoStockBajoDTO> productos = reporteService.obtenerProductosStockBajo(empresaId);
        return ResponseEntity.ok(productos);
    }

    /**
     * GET /api/inventario/reportes/top-movimientos?empresaId=1&limit=10
     * 
     * Obtiene los productos más movidos (últimos 90 días)
     */
    @Operation(summary = "Obtener productos más movidos")
    @GetMapping("/top-movimientos")
    public ResponseEntity<List<ProductoTopMovimientosDTO>> obtenerTopProductosMasMovidos(
            @Parameter(description = "ID de la empresa")
            @RequestParam Long empresaId,
            @Parameter(description = "Cantidad de productos a retornar")
            @RequestParam(defaultValue = "10") int limit
    ) {
        log.info("GET /api/inventario/reportes/top-movimientos - empresaId: {}, limit: {}", empresaId, limit);
        List<ProductoTopMovimientosDTO> productos = reporteService.obtenerTopProductosMasMovidos(empresaId, limit);
        return ResponseEntity.ok(productos);
    }

    /**
     * GET /api/inventario/reportes/sin-movimiento?empresaId=1&dias=30
     * 
     * Obtiene productos sin movimiento en X días
     */
    @Operation(summary = "Obtener productos sin movimiento")
    @GetMapping("/sin-movimiento")
    public ResponseEntity<List<ProductoSinMovimientoDTO>> obtenerProductosSinMovimiento(
            @Parameter(description = "ID de la empresa")
            @RequestParam Long empresaId,
            @Parameter(description = "Días sin movimiento")
            @RequestParam(defaultValue = "30") int dias
    ) {
        log.info("GET /api/inventario/reportes/sin-movimiento - empresaId: {}, dias: {}", empresaId, dias);
        List<ProductoSinMovimientoDTO> productos = reporteService.obtenerProductosSinMovimiento(empresaId, dias);
        return ResponseEntity.ok(productos);
    }

    /**
     * GET /api/inventario/reportes/valor-por-almacen?empresaId=1
     * 
     * Obtiene el valor del inventario agrupado por almacén
     */
    @Operation(summary = "Obtener valor de inventario por almacén")
    @GetMapping("/valor-por-almacen")
    public ResponseEntity<List<ValorInventarioPorAlmacenDTO>> obtenerValorPorAlmacen(
            @Parameter(description = "ID de la empresa")
            @RequestParam Long empresaId
    ) {
        log.info("GET /api/inventario/reportes/valor-por-almacen - empresaId: {}", empresaId);
        List<ValorInventarioPorAlmacenDTO> valores = reporteService.obtenerValorPorAlmacen(empresaId);
        return ResponseEntity.ok(valores);
    }

    /**
     * GET /api/inventario/reportes/rotacion?empresaId=1
     * 
     * Calcula la rotación de inventario (últimos 12 meses)
     */
    @Operation(summary = "Calcular rotación de inventario")
    @GetMapping("/rotacion")
    public ResponseEntity<List<RotacionInventarioDTO>> calcularRotacionInventario(
            @Parameter(description = "ID de la empresa")
            @RequestParam Long empresaId
    ) {
        log.info("GET /api/inventario/reportes/rotacion - empresaId: {}", empresaId);
        List<RotacionInventarioDTO> rotacion = reporteService.calcularRotacionInventario(empresaId);
        return ResponseEntity.ok(rotacion);
    }
}
