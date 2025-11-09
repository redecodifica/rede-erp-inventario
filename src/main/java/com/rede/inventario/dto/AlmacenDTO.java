package com.rede.inventario.dto;

import lombok.*;

/**
 * DTO para respuestas de Almacén
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlmacenDTO {
    private Long id;
    private Long empresaId;
    private Long establecimientoId;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String tipoAlmacen;
    private String direccion;
    private Long responsableId;
    private String responsableNombre;
    private Boolean esPrincipal;
    private Boolean activo;
}
