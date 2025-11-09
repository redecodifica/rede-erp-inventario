package com.rede.inventario.dto.request;

import com.rede.inventario.entity.ReservaStock.TipoReserva;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Request DTO: Crear Reserva de Stock
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrearReservaRequest {

    @NotNull(message = "El ID del producto es obligatorio")
    private Long productoId;

    @NotNull(message = "El ID del almacén es obligatorio")
    private Long almacenId;

    private Long stockId; // Opcional, se puede buscar por productoId + almacenId

    @NotNull(message = "La cantidad es obligatoria")
    @DecimalMin(value = "0.0001", message = "La cantidad debe ser mayor a 0")
    private BigDecimal cantidad;

    @NotNull(message = "El tipo de reserva es obligatorio")
    private TipoReserva tipoReserva;

    // Documento origen
    @Size(max = 50, message = "El tipo de documento no puede exceder 50 caracteres")
    private String documentoOrigenTipo; // Ej: PEDIDO_VENTA, ORDEN_PRODUCCION

    private Long documentoOrigenId;

    @Size(max = 50, message = "El número de documento no puede exceder 50 caracteres")
    private String documentoOrigenNumero; // Ej: PV-2024-0001

    // Vencimiento (opcional)
    private LocalDateTime fechaVencimiento;

    // Observaciones
    @Size(max = 200, message = "El motivo no puede exceder 200 caracteres")
    private String motivoReserva;

    @Size(max = 1000, message = "Las observaciones no pueden exceder 1000 caracteres")
    private String observaciones;
}
