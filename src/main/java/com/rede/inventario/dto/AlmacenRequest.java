package com.rede.inventario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * DTO para crear/actualizar Almacén
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlmacenRequest {
    
    @NotNull(message = "El establecimiento es obligatorio")
    private Long establecimientoId;
    
    @NotBlank(message = "El código es obligatorio")
    private String codigo;
    
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    
    private String descripcion;
    
    @NotBlank(message = "El tipo de almacén es obligatorio")
    private String tipoAlmacen; // PRINCIPAL, SECUNDARIO, TRANSITO, MERMA
    
    private String direccion;
    
    private Long responsableId;
    
    private Boolean esPrincipal = false;
    
    private Boolean activo = true;
}
