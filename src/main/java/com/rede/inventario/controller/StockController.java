package com.rede.inventario.controller;

import com.rede.inventario.dto.StockDTO;
import com.rede.inventario.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Controller: Gestión de Stock
 */
@RestController
@RequestMapping("/stock")
@RequiredArgsConstructor
@Tag(name = "Stock", description = "API de gestión de stock por almacén")
@SecurityRequirement(name = "Bearer JWT")
public class StockController {

    private final StockService stockService;

    @GetMapping("/almacen/{almacenId}/producto/{productoId}")
    @Operation(summary = "Obtener stock específico", 
               description = "Obtiene el stock de un producto en un almacén específico")
    public ResponseEntity<StockDTO> obtenerStock(
            @PathVariable Long almacenId,
            @PathVariable Long productoId) {
        return ResponseEntity.ok(
                stockService.obtenerStockPorAlmacenYProducto(almacenId, productoId));
    }

    @GetMapping("/producto/{productoId}")
    @Operation(summary = "Stock por producto", 
               description = "Obtiene el stock de un producto en todos los almacenes")
    public ResponseEntity<List<StockDTO>> obtenerStockPorProducto(@PathVariable Long productoId) {
        return ResponseEntity.ok(stockService.obtenerStockPorProducto(productoId));
    }

    @GetMapping("/almacen/{almacenId}")
    @Operation(summary = "Stock por almacén", 
               description = "Obtiene todos los productos con stock en un almacén")
    public ResponseEntity<List<StockDTO>> obtenerStockPorAlmacen(@PathVariable Long almacenId) {
        return ResponseEntity.ok(stockService.obtenerStockPorAlmacen(almacenId));
    }

    @GetMapping("/almacen/{almacenId}/disponible")
    @Operation(summary = "Stock disponible", 
               description = "Obtiene productos con stock disponible (cantidad > 0)")
    public ResponseEntity<List<StockDTO>> obtenerStockDisponible(@PathVariable Long almacenId) {
        return ResponseEntity.ok(stockService.obtenerStockDisponible(almacenId));
    }

    @PostMapping("/reservar")
    @Operation(summary = "Reservar stock", 
               description = "Reserva stock para ventas o producción")
    public ResponseEntity<Void> reservarStock(
            @RequestParam Long almacenId,
            @RequestParam Long productoId,
            @RequestParam BigDecimal cantidad) {
        stockService.reservarStock(almacenId, productoId, cantidad);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/liberar")
    @Operation(summary = "Liberar reserva", 
               description = "Libera una reserva de stock previamente realizada")
    public ResponseEntity<Void> liberarReserva(
            @RequestParam Long almacenId,
            @RequestParam Long productoId,
            @RequestParam BigDecimal cantidad) {
        stockService.liberarReserva(almacenId, productoId, cantidad);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/ubicacion")
    @Operation(summary = "Actualizar ubicación", 
               description = "Actualiza la ubicación física del stock")
    public ResponseEntity<StockDTO> actualizarUbicacion(
            @RequestParam Long almacenId,
            @RequestParam Long productoId,
            @RequestParam String ubicacionFisica) {
        return ResponseEntity.ok(
                stockService.actualizarUbicacion(almacenId, productoId, ubicacionFisica));
    }

    @GetMapping("/verificar")
    @Operation(summary = "Verificar disponibilidad", 
               description = "Verifica si hay stock disponible suficiente")
    public ResponseEntity<Boolean> verificarDisponibilidad(
            @RequestParam Long almacenId,
            @RequestParam Long productoId,
            @RequestParam BigDecimal cantidad) {
        return ResponseEntity.ok(
                stockService.verificarDisponibilidad(almacenId, productoId, cantidad));
    }
}
