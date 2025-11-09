package com.rede.inventario.dto.reporte;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoSinMovimientoDTO {
    private Long productoId;
    private String productoNombre;
    private String productoSku;
    private Long almacenId;
    private String almacenNombre;
    private BigDecimal cantidadActual;
    private BigDecimal valorStock;
    private LocalDateTime ultimoMovimiento;
    private Integer diasSinMovimiento;
}
