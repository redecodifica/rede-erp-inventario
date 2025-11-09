package com.rede.inventario.dto.reporte;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardInventarioDTO {
    
    // KPIs Principales
    private BigDecimal valorTotalInventario;
    private Integer totalProductos;
    private Integer productosConStock;
    private Integer productosSinStock;
    private Integer cantidadProductosStockBajo;
    
    // Listas de análisis
    private List<ProductoStockBajoDTO> productosStockBajo;
    private List<ProductoTopMovimientosDTO> topProductosMasMovidos;
    private List<ProductoSinMovimientoDTO> productosSinMovimiento;
    
    // Análisis por almacén
    private List<ValorInventarioPorAlmacenDTO> valorPorAlmacen;
}
