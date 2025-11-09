package com.rede.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para Unidad de Medida SUNAT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnidadMedidaDTO {
    private Long id;
    private Long empresaId;
    private String codigo;
    private String codigoInterno;
    private String nombre;
    private String simbolo;
    private String tipo;
    private Boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private Long cantidadProductos; // Contador de productos que usan esta unidad
}
