package com.rede.inventario.dto;

import lombok.*;

import java.math.BigDecimal;

/**
 * DTO para respuestas de Producto
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoDTO {
    private Long id;
    private Long empresaId;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Long categoriaId;
    private String categoriaNombre;
    private Long marcaId;
    private String marcaNombre;
    private String codigoSunat;
    private String tipoProducto;
    private String tipoAfectacionIgv;
    private Long unidadMedidaId;
    private String unidadMedidaCodigo;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;
    private Long monedaId;
    private String monedaCodigo;
    private BigDecimal stockMinimo;
    private BigDecimal stockMaximo;
    private Boolean controlLote;
    private Boolean controlSerie;
    private Boolean permiteDecimales;
    private String imagenUrl;
    private Boolean activo;
    
    // Stock actual (se obtiene de Stock table)
    private BigDecimal stockActual;
    private BigDecimal stockDisponible;
}
