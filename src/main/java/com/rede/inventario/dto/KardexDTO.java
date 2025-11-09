package com.rede.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para el Kardex valorizado
 * Muestra el historial de movimientos con cálculos de saldos
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KardexDTO {
    
    private Long id;
    private Long empresaId;
    
    // Información del movimiento
    private LocalDateTime fechaMovimiento;
    private String tipoMovimiento;      // INGRESO, SALIDA, AJUSTE, TRANSFERENCIA
    private String tipoOperacion;       // COMPRA, VENTA, DEVOLUCION, etc.
    private String numeroDocumento;
    private String observaciones;
    
    // Información del producto
    private Long productoId;
    private String productoSku;
    private String productoNombre;
    
    // Información del almacén
    private Long almacenId;
    private String almacenNombre;
    
    // ENTRADAS
    private BigDecimal cantidadEntrada;
    private BigDecimal costoUnitarioEntrada;
    private BigDecimal costoTotalEntrada;
    
    // SALIDAS
    private BigDecimal cantidadSalida;
    private BigDecimal costoUnitarioSalida;
    private BigDecimal costoTotalSalida;
    
    // SALDO
    private BigDecimal cantidadSaldo;
    private BigDecimal costoUnitarioPromedio;
    private BigDecimal costoTotalSaldo;
    
    // Metadatos
    private LocalDateTime fechaRegistro;
    private Long usuarioId;
    
    /**
     * Calcula si es un movimiento de entrada o salida
     */
    public boolean isEntrada() {
        return cantidadEntrada != null && cantidadEntrada.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * Calcula si es un movimiento de salida
     */
    public boolean isSalida() {
        return cantidadSalida != null && cantidadSalida.compareTo(BigDecimal.ZERO) > 0;
    }
}
