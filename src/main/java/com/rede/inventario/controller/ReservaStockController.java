package com.rede.inventario.controller;

import com.rede.inventario.dto.request.ActualizarReservaRequest;
import com.rede.inventario.dto.request.CrearReservaRequest;
import com.rede.inventario.dto.request.LiberarReservaRequest;
import com.rede.inventario.dto.response.ReservaStockDTO;
import com.rede.inventario.service.ReservaStockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/reservas")
@RequiredArgsConstructor
@Tag(name = "Reservas de Stock", description = "Gestión de reservas de inventario")
public class ReservaStockController {

    private final ReservaStockService reservaStockService;

    /**
     * CREAR RESERVA
     */
    @PostMapping
    @Operation(summary = "Crear reserva de stock", 
               description = "Reserva stock para ventas, producción o transferencias")
    public ResponseEntity<ReservaStockDTO> crearReserva(
        @RequestHeader("X-Empresa-ID") Long empresaId,
        @RequestHeader("X-Usuario-ID") Long usuarioId,
        @Valid @RequestBody CrearReservaRequest request
    ) {
        log.info("📥 POST /reservas - Empresa: {}, Producto: {}, Cantidad: {}", 
            empresaId, request.getProductoId(), request.getCantidad());
        
        try {
            ReservaStockDTO reserva = reservaStockService.reservarStock(request, empresaId, usuarioId);
            return ResponseEntity.status(HttpStatus.CREATED).body(reserva);
        } catch (IllegalArgumentException e) {
            log.error("❌ Error al crear reserva: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * CONSULTAR RESERVA
     */
    @GetMapping("/{id}")
    @Operation(summary = "Consultar reserva por ID")
    public ResponseEntity<ReservaStockDTO> consultarReserva(
        @RequestHeader("X-Empresa-ID") Long empresaId,
        @PathVariable Long id
    ) {
        log.info("📥 GET /reservas/{} - Empresa: {}", id, empresaId);
        ReservaStockDTO reserva = reservaStockService.consultarReserva(id, empresaId);
        return ResponseEntity.ok(reserva);
    }

    /**
     * LISTAR RESERVAS ACTIVAS
     */
    @GetMapping
    @Operation(summary = "Listar reservas activas", 
               description = "Filtra por producto, almacén o muestra todas las activas")
    public ResponseEntity<List<ReservaStockDTO>> listarReservasActivas(
        @RequestHeader("X-Empresa-ID") Long empresaId,
        @Parameter(description = "ID del producto (opcional)")
        @RequestParam(required = false) Long productoId,
        @Parameter(description = "ID del almacén (opcional)")
        @RequestParam(required = false) Long almacenId
    ) {
        log.info("📥 GET /reservas - Empresa: {}, Producto: {}, Almacén: {}", 
            empresaId, productoId, almacenId);
        
        List<ReservaStockDTO> reservas = reservaStockService.listarReservasActivas(
            empresaId, productoId, almacenId
        );
        return ResponseEntity.ok(reservas);
    }

    /**
     * LIBERAR RESERVA (total o parcial)
     */
    @PutMapping("/{id}/liberar")
    @Operation(summary = "Liberar reserva", 
               description = "Libera total o parcialmente una reserva activa")
    public ResponseEntity<ReservaStockDTO> liberarReserva(
        @RequestHeader("X-Empresa-ID") Long empresaId,
        @RequestHeader("X-Usuario-ID") Long usuarioId,
        @PathVariable Long id,
        @Valid @RequestBody LiberarReservaRequest request
    ) {
        log.info("📥 PUT /reservas/{}/liberar - Empresa: {}, Cantidad: {}", 
            id, empresaId, request.getCantidad());
        
        try {
            ReservaStockDTO reserva = reservaStockService.liberarReserva(id, request, empresaId, usuarioId);
            return ResponseEntity.ok(reserva);
        } catch (IllegalArgumentException e) {
            log.error("❌ Error al liberar reserva: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * CONSUMIR RESERVA
     */
    @PutMapping("/{id}/consumir")
    @Operation(summary = "Consumir reserva", 
               description = "Marca la reserva como consumida (ya se usó el stock)")
    public ResponseEntity<ReservaStockDTO> consumirReserva(
        @RequestHeader("X-Empresa-ID") Long empresaId,
        @RequestHeader("X-Usuario-ID") Long usuarioId,
        @PathVariable Long id
    ) {
        log.info("📥 PUT /reservas/{}/consumir - Empresa: {}", id, empresaId);
        
        try {
            ReservaStockDTO reserva = reservaStockService.consumirReserva(id, empresaId, usuarioId);
            return ResponseEntity.ok(reserva);
        } catch (IllegalArgumentException e) {
            log.error("❌ Error al consumir reserva: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * ACTUALIZAR RESERVA (extender vencimiento, observaciones)
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar reserva", 
               description = "Actualiza fecha de vencimiento u observaciones")
    public ResponseEntity<ReservaStockDTO> actualizarReserva(
        @RequestHeader("X-Empresa-ID") Long empresaId,
        @PathVariable Long id,
        @Valid @RequestBody ActualizarReservaRequest request
    ) {
        log.info("📥 PUT /reservas/{} - Empresa: {}", id, empresaId);
        
        try {
            ReservaStockDTO reserva = reservaStockService.actualizarReserva(id, request, empresaId);
            return ResponseEntity.ok(reserva);
        } catch (IllegalArgumentException e) {
            log.error("❌ Error al actualizar reserva: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * EXPIRAR RESERVAS VENCIDAS (endpoint manual, también se ejecuta automáticamente)
     */
    @PostMapping("/expirar-vencidas")
    @Operation(summary = "Expirar reservas vencidas", 
               description = "Ejecuta manualmente la expiración de reservas vencidas")
    public ResponseEntity<Map<String, Object>> expirarReservasVencidas() {
        log.info("📥 POST /reservas/expirar-vencidas");
        
        int cantidad = reservaStockService.expirarReservasVencidas();
        
        return ResponseEntity.ok(Map.of(
            "mensaje", "Proceso de expiración ejecutado",
            "reservasExpiradas", cantidad
        ));
    }

    /**
     * CANCELAR RESERVA (alias de liberar total)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar reserva", 
               description = "Cancela completamente una reserva (libera todo el pendiente)")
    public ResponseEntity<ReservaStockDTO> cancelarReserva(
        @RequestHeader("X-Empresa-ID") Long empresaId,
        @RequestHeader("X-Usuario-ID") Long usuarioId,
        @PathVariable Long id,
        @RequestParam(required = false) String motivo
    ) {
        log.info("📥 DELETE /reservas/{} - Empresa: {}", id, empresaId);
        
        try {
            LiberarReservaRequest request = LiberarReservaRequest.builder()
                .cantidad(null) // null = liberar todo
                .motivo(motivo != null ? motivo : "Cancelación de reserva")
                .build();
            
            ReservaStockDTO reserva = reservaStockService.liberarReserva(id, request, empresaId, usuarioId);
            return ResponseEntity.ok(reserva);
        } catch (IllegalArgumentException e) {
            log.error("❌ Error al cancelar reserva: {}", e.getMessage());
            throw e;
        }
    }
}
