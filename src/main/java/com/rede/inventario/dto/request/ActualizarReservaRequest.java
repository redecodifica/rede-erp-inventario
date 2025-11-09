package com.rede.inventario.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Request DTO: Actualizar Reserva (extender vencimiento, agregar observaciones)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActualizarReservaRequest {

    private LocalDateTime nuevaFechaVencimiento;

    @Size(max = 1000, message = "Las observaciones no pueden exceder 1000 caracteres")
    private String observaciones;
}
