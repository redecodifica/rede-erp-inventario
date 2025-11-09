package com.rede.inventario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

/**
 * DTO para crear/actualizar Producto
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoRequest {
    
    @NotBlank(message = "El código es obligatorio")
    private String codigo;
    
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    
    private String descripcion;
    
    private Long categoriaId;
    private Long marcaId;
    
    @NotBlank(message = "El código SUNAT es obligatorio")
    private String codigoSunat;
    
    @NotBlank(message = "El tipo de producto es obligatorio")
    private String tipoProducto; // BIEN, SERVICIO
    
    @NotBlank(message = "El tipo de afectación IGV es obligatorio")
    private String tipoAfectacionIgv;
    
    @NotNull(message = "La unidad de medida es obligatoria")
    private Long unidadMedidaId;
    
    private BigDecimal precioCompra;
    
    @NotNull(message = "El precio de venta es obligatorio")
    @Positive(message = "El precio debe ser mayor a cero")
    private BigDecimal precioVenta;
    
    @NotNull(message = "La moneda es obligatoria")
    private Long monedaId;
    
    private BigDecimal stockMinimo;
    private BigDecimal stockMaximo;
    
    private Boolean controlLote = false;
    private Boolean controlSerie = false;
    private Boolean permiteDecimales = false;
    
    private String imagenUrl;
    private Boolean activo = true;
}
