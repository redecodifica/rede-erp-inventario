package com.rede.inventario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaProductoRequest {
    
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder los 100 caracteres")
    private String nombre;
    
    @Size(max = 1000, message = "La descripción no puede exceder los 1000 caracteres")
    private String descripcion;
    
    private Long categoriaPadreId;
    
    @Size(max = 50, message = "El código no puede exceder los 50 caracteres")
    private String codigo;
    
    private Boolean activo = true;
    
    private Integer ordenVisualizacion;
    
    @NotNull(message = "Debe indicar si permite productos")
    private Boolean permiteProductos = true;
    
    @Size(max = 500, message = "La URL de imagen no puede exceder los 500 caracteres")
    private String imagenUrl;
    
    @Size(max = 7, message = "El color debe ser un código hexadecimal (#RRGGBB)")
    private String color;
    
    @Size(max = 50, message = "El icono no puede exceder los 50 caracteres")
    private String icono;
}
