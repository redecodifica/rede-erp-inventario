package com.rede.inventario.controller;

import com.rede.inventario.dto.KardexDTO;
import com.rede.inventario.dto.KardexResumenDTO;
import com.rede.inventario.service.KardexService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * Controller: Kardex
 * Endpoints para consultar el Kardex valorizado
 */
@RestController
@RequestMapping("/kardex")
@RequiredArgsConstructor
@Slf4j
public class KardexController {

    private final KardexService kardexService;

    /**
     * GET /kardex/producto/{productoId}
     * Obtiene el kardex de un producto (todos los almacenes)
     */
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<Page<KardexDTO>> getKardexPorProducto(
            @PathVariable Long productoId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        log.info("GET /kardex/producto/{} - page: {}, size: {}", productoId, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<KardexDTO> kardex = kardexService.getKardexPorProducto(productoId, pageable);
        
        return ResponseEntity.ok(kardex);
    }

    /**
     * GET /kardex/producto/{productoId}/almacen/{almacenId}
     * Obtiene el kardex de un producto en un almacén específico
     */
    @GetMapping("/producto/{productoId}/almacen/{almacenId}")
    public ResponseEntity<Page<KardexDTO>> getKardexPorProductoYAlmacen(
            @PathVariable Long productoId,
            @PathVariable Long almacenId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        log.info("GET /kardex/producto/{}/almacen/{} - page: {}, size: {}", 
                 productoId, almacenId, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<KardexDTO> kardex = kardexService.getKardexPorProductoYAlmacen(
                productoId, almacenId, pageable);
        
        return ResponseEntity.ok(kardex);
    }

    /**
     * GET /kardex/valorizado
     * Obtiene el kardex valorizado con resumen de un período
     * 
     * Parámetros:
     * - productoId: ID del producto (requerido)
     * - almacenId: ID del almacén (requerido)
     * - fechaInicio: Fecha de inicio (opcional, default: hace 30 días)
     * - fechaFin: Fecha de fin (opcional, default: hoy)
     */
    @GetMapping("/valorizado")
    public ResponseEntity<KardexResumenDTO> getKardexValorizado(
            @RequestParam Long productoId,
            @RequestParam Long almacenId,
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
            LocalDateTime fechaInicio,
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
            LocalDateTime fechaFin) {
        
        // Valores por defecto
        if (fechaInicio == null) {
            fechaInicio = LocalDateTime.now().minusDays(30);
        }
        if (fechaFin == null) {
            fechaFin = LocalDateTime.now();
        }
        
        log.info("GET /kardex/valorizado - Producto: {}, Almacén: {}, Desde: {}, Hasta: {}", 
                 productoId, almacenId, fechaInicio, fechaFin);
        
        KardexResumenDTO resumen = kardexService.getKardexValorizado(
                productoId, almacenId, fechaInicio, fechaFin);
        
        return ResponseEntity.ok(resumen);
    }

    /**
     * POST /kardex/regenerar
     * Regenera el Kardex a partir de los movimientos existentes
     * USAR SOLO UNA VEZ para poblar kardex desde movimientos históricos
     */
    @PostMapping("/regenerar")
    public ResponseEntity<?> regenerarKardex() {
        log.info("POST /kardex/regenerar - Iniciando regeneración de Kardex...");
        
        try {
            kardexService.regenerarKardexCompleto();
            return ResponseEntity.ok()
                .body("Kardex regenerado exitosamente a partir de movimientos existentes");
        } catch (Exception e) {
            log.error("Error al regenerar Kardex", e);
            return ResponseEntity.internalServerError()
                .body("Error al regenerar Kardex: " + e.getMessage());
        }
    }
}
