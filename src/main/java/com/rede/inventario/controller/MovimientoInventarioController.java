package com.rede.inventario.controller;

import com.rede.inventario.dto.CrearMovimientoRequest;
import com.rede.inventario.dto.MovimientoInventarioDTO;
import com.rede.inventario.entity.MovimientoInventario.TipoMovimiento;
import com.rede.inventario.service.MovimientoInventarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Controller para gestión de Movimientos de Inventario
 * 
 * @author Rede ERP
 */
@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MovimientoInventarioController {
    
    private final MovimientoInventarioService movimientoService;
    
    /**
     * Registrar un nuevo movimiento de inventario
     * POST /movimientos
     */
    @PostMapping
    public ResponseEntity<MovimientoInventarioDTO> registrarMovimiento(
            @Valid @RequestBody CrearMovimientoRequest request) {
        
        log.info("POST /movimientos - Tipo: {}, Producto: {}, Cantidad: {}", 
                request.getTipoMovimiento(), request.getProductoId(), request.getCantidad());
        
        try {
            MovimientoInventarioDTO resultado = movimientoService.registrarMovimiento(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.error("Error de validación al registrar movimiento: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado al registrar movimiento", e);
            throw new RuntimeException("Error al registrar movimiento: " + e.getMessage(), e);
        }
    }
    
    /**
     * Buscar movimientos con filtros
     * GET /movimientos
     */
    @GetMapping
    public ResponseEntity<Page<MovimientoInventarioDTO>> buscarMovimientos(
            @RequestParam(required = false) Long productoId,
            @RequestParam(required = false) Long almacenId,
            @RequestParam(required = false) TipoMovimiento tipoMovimiento,
            @RequestParam(required = false) Boolean anulado,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime fechaHasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET /movimientos - productoId: {}, almacenId: {}, tipo: {}, anulado: {}, page: {}, size: {}", 
                productoId, almacenId, tipoMovimiento, anulado, page, size);
        
        Page<MovimientoInventarioDTO> movimientos = movimientoService.buscarMovimientos(
                productoId,
                almacenId,
                tipoMovimiento,
                anulado,
                fechaDesde,
                fechaHasta,
                page,
                size
        );
        
        return ResponseEntity.ok(movimientos);
    }
    
    /**
     * Obtener movimiento por ID
     * GET /movimientos/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<MovimientoInventarioDTO> obtenerPorId(@PathVariable Long id) {
        log.info("GET /movimientos/{} - Obteniendo movimiento", id);
        
        MovimientoInventarioDTO movimiento = movimientoService.obtenerPorId(id);
        return ResponseEntity.ok(movimiento);
    }
    
    /**
     * Obtener Kardex de un producto
     * GET /movimientos/kardex/{productoId}
     */
    @GetMapping("/kardex/{productoId}")
    public ResponseEntity<List<MovimientoInventarioDTO>> obtenerKardex(
            @PathVariable Long productoId,
            @RequestParam(required = false) Long almacenId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime fechaHasta) {
        
        log.info("GET /movimientos/kardex/{} - almacenId: {}, fechaDesde: {}, fechaHasta: {}", 
                productoId, almacenId, fechaDesde, fechaHasta);
        
        List<MovimientoInventarioDTO> kardex = movimientoService.obtenerKardex(
                productoId,
                almacenId,
                fechaDesde,
                fechaHasta
        );
        
        return ResponseEntity.ok(kardex);
    }
    
    /**
     * Anular un movimiento
     * POST /movimientos/{id}/anular
     */
    @PostMapping("/{id}/anular")
    public ResponseEntity<MovimientoInventarioDTO> anularMovimiento(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {
        
        Long usuarioId = payload.get("usuarioId") != null ? 
                Long.valueOf(payload.get("usuarioId").toString()) : 1L;
        String motivo = payload.get("motivo") != null ? 
                payload.get("motivo").toString() : "Anulación solicitada por usuario";
        
        log.info("POST /movimientos/{}/anular - usuarioId: {}, motivo: {}", id, usuarioId, motivo);
        
        try {
            MovimientoInventarioDTO resultado = movimientoService.anularMovimiento(id, usuarioId, motivo);
            return ResponseEntity.ok(resultado);
        } catch (IllegalStateException e) {
            log.error("Error al anular movimiento: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado al anular movimiento", e);
            throw new RuntimeException("Error al anular movimiento: " + e.getMessage(), e);
        }
    }
    
    /**
     * Endpoint de prueba
     * GET /movimientos/test
     */
    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        return ResponseEntity.ok(Map.of(
                "status", "OK",
                "message", "MovimientoInventario Controller funcionando correctamente",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
