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
public class ValorInventarioPorAlmacenDTO {
    private Long almacenId;
    private String almacenNombre;
    private Integer totalProductos;
    private BigDecimal valorTotal;
    private BigDecimal cantidadTotalFisica;
    private BigDecimal cantidadTotalDisponible;
    private BigDecimal cantidadTotalReservada;
}
