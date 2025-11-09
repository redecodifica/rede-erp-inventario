package com.rede.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO: Marca (Response)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarcaDTO {
    private Long id;
    private Long empresaId;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String paisOrigen;
    private Boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private Long cantidadProductos; // Contador de productos con esta marca
}
