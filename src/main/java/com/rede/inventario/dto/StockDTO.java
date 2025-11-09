package com.rede.inventario.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para respuestas de Stock
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockDTO {
    private Long id;
    private Long almacenId;
    private String almacenNombre;
    private String almacenCodigo;
    private Long productoId;
    private String productoNombre;
    private String productoCodigo;
    private String productoSku;
    private String productoCodigoBarras;
    
    private BigDecimal cantidadActual;
    private BigDecimal cantidadReservada;
    private BigDecimal cantidadDisponible;
    private BigDecimal costoPromedio;
    private BigDecimal costoTotal;
    
    // Límites del producto
    private BigDecimal stockMinimo;
    private BigDecimal stockMaximo;
    
    // Estado del stock
    private String estadoStock; // OK, BAJO, SOBRE, CRITICO
    
    // Unidad de medida
    private String unidadMedida;
    
    private String ubicacionFisica;
    private LocalDateTime fechaUltimaActualizacion;
    
    /**
     * Calcula el estado del stock basado en los límites
     */
    public void calcularEstadoStock() {
        if (cantidadActual == null || stockMinimo == null) {
            this.estadoStock = "OK";
            return;
        }
        
        BigDecimal cantidad = cantidadActual;
        
        // CRITICO: Menos del 50% del mínimo
        if (stockMinimo.compareTo(BigDecimal.ZERO) > 0 && 
            cantidad.compareTo(stockMinimo.multiply(new BigDecimal("0.5"))) < 0) {
            this.estadoStock = "CRITICO";
        }
        // BAJO: Menos del mínimo
        else if (cantidad.compareTo(stockMinimo) < 0) {
            this.estadoStock = "BAJO";
        }
        // SOBRE: Más del máximo
        else if (stockMaximo != null && cantidad.compareTo(stockMaximo) > 0) {
            this.estadoStock = "SOBRE";
        }
        // OK: Dentro del rango
        else {
            this.estadoStock = "OK";
        }
    }
}
