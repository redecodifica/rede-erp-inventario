package com.rede.inventario.dto;

import com.rede.inventario.entity.Conteo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConteoDTO {
    private Long id;
    private Long empresaId;
    private Long almacenId;
    private String almacenNombre;
    private Conteo.TipoConteo tipoConteo;
    private Conteo.EstadoConteo estado;
    private LocalDate fechaConteo;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private LocalDateTime fechaAprobacion;
    private Long usuarioCreacionId;
    private Long usuarioAprobadorId;
    private String observaciones;
    private Long totalProductos;
    private Long productosContados;
    private Long productosPendientes;
    private Long totalAjustes;
}
