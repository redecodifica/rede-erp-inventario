package com.rede.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrarConteoRequest {
    private Long idDetalle;
    private BigDecimal cantidadContada;
    private String observaciones;
}
