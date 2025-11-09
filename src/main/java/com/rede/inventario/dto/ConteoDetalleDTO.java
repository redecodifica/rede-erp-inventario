package com.rede.inventario.dto;

import com.rede.inventario.entity.ConteoDetalle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConteoDetalleDTO {
    private Long id;
    private Long conteoId;
    private Long productoId;
    private String productoNombre;
    private String productoSku;
    private BigDecimal cantidadSistema;
    private BigDecimal cantidadContada;
    private BigDecimal diferencia;
    private ConteoDetalle.EstadoDetalle estado;
    private LocalDateTime fechaConteo;
    private String observaciones;
}
