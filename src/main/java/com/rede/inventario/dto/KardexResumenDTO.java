package com.rede.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para el resumen del Kardex
 * Incluye totales y estadísticas del período
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KardexResumenDTO {
    
    // Información del producto
    private Long productoId;
    private String productoSku;
    private String productoNombre;
    private String unidadMedida;
    
    // Información del almacén (opcional)
    private Long almacenId;
    private String almacenNombre;
    
    // Período del reporte
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    
    // Stock inicial
    private BigDecimal stockInicial;
    private BigDecimal valorInicial;
    
    // Totales del período
    private BigDecimal totalEntradas;
    private BigDecimal valorEntradas;
    private BigDecimal totalSalidas;
    private BigDecimal valorSalidas;
    
    // Stock final
    private BigDecimal stockFinal;
    private BigDecimal valorFinal;
    private BigDecimal costoPromedioFinal;
    
    // Movimientos
    private Integer totalMovimientos;
    private List<KardexDTO> movimientos;
    
    // Método de costeo
    private String metodoCosteo; // PROMEDIO, FIFO, LIFO
}
