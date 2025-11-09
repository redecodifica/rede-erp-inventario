package com.rede.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaProductoDTO {
    private Long id;
    private Long empresaId;
    private String nombre;
    private String descripcion;
    private Long categoriaPadreId;
    private String categoriaPadreNombre;
    private String codigo;
    private Boolean activo;
    private Integer ordenVisualizacion;
    private Boolean permiteProductos;
    private String imagenUrl;
    private String color;
    private String icono;
    private Integer nivelJerarquia;
    private String rutaJerarquia;
    private Long cantidadProductos;
    private Long cantidadSubcategorias;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
