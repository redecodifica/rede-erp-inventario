package com.rede.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoCategoriaDTO {
    private Long id;
    private Long productoId;
    private Long categoriaId;
    private String categoriaNombre;
    private String categoriaCodigo;
    private Boolean esPrincipal;
    private Integer orden;
    private LocalDateTime fechaAsignacion;
}
