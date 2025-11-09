package com.rede.inventario.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO: Liberar Reserva (total o parcial)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiberarReservaRequest {

    @DecimalMin(value = "0.0001", message = "La cantidad debe ser mayor a 0")
    private BigDecimal cantidad; // Si es null, se libera todo el pendiente

    @Size(max = 200, message = "El motivo no puede exceder 200 caracteres")
    private String motivo;

    @Size(max = 1000, message = "Las observaciones no pueden exceder 1000 caracteres")
    private String observaciones;
}
