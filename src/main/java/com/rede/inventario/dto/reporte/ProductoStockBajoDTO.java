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
public class ProductoStockBajoDTO {
    private Long productoId;
    private String productoNombre;
    private String productoSku;
    private Long almacenId;
    private String almacenNombre;
    private BigDecimal cantidadActual;
    private BigDecimal stockMinimo;
    private BigDecimal stockMaximo;
    private BigDecimal faltante; // stockMinimo - cantidadActual
    private String nivel; // "CRITICO", "BAJO", "NORMAL"
}
