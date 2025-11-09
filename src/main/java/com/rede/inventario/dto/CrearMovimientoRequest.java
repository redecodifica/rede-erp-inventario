package com.rede.inventario.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rede.inventario.entity.MovimientoInventario.TipoMovimiento;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para crear un nuevo MovimientoInventario
 * 
 * @author Rede ERP
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrearMovimientoRequest {
    
    @NotNull(message = "El tipo de movimiento es obligatorio")
    private TipoMovimiento tipoMovimiento;
    
    @NotNull(message = "El almacén de origen es obligatorio")
    private Long almacenOrigenId;
    
    // Solo requerido para TRANSFERENCIAS
    private Long almacenDestinoId;
    
    @NotNull(message = "El producto es obligatorio")
    private Long productoId;
    
    @NotNull(message = "La cantidad es obligatoria")
    @DecimalMin(value = "0.01", message = "La cantidad debe ser mayor que 0")
    private BigDecimal cantidad;
    
    @DecimalMin(value = "0.00", message = "El costo unitario debe ser mayor o igual a 0")
    private BigDecimal costoUnitario;
    
    @Size(max = 500, message = "El motivo no puede exceder 500 caracteres")
    private String motivo;
    
    @Size(max = 50, message = "El documento de referencia no puede exceder 50 caracteres")
    private String documentoReferencia;
    
    @Size(max = 30, message = "El tipo de documento no puede exceder 30 caracteres")
    private String tipoDocumentoReferencia;
    
    private Long loteId;
    private Long serieId;
    
    @NotNull(message = "El usuario es obligatorio")
    private Long usuarioId;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fechaMovimiento;
    
    @Size(max = 1000, message = "Las observaciones no pueden exceder 1000 caracteres")
    private String observaciones;
}
