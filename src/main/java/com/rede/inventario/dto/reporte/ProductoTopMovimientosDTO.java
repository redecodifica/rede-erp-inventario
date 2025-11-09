package com.rede.inventario.dto.reporte;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoTopMovimientosDTO {
    private Long productoId;
    private String productoNombre;
    private String productoSku;
    private Long totalMovimientos;
    private BigDecimal cantidadTotalMovida;
    private BigDecimal valorTotalMovimientos;
    private String tipoMovimientoPrincipal; // INGRESO, SALIDA, etc.
}
