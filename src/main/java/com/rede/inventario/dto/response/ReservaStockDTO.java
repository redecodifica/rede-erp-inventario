package com.rede.inventario.dto.response;

import com.rede.inventario.entity.ReservaStock;
import com.rede.inventario.entity.ReservaStock.EstadoReserva;
import com.rede.inventario.entity.ReservaStock.TipoReserva;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO: Reserva de Stock
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservaStockDTO {

    private Long id;
    private Long empresaId;
    private Long stockId;
    private Long productoId;
    private String productoNombre;
    private String productoCodigo;
    private Long almacenId;
    private String almacenNombre;
    
    private TipoReserva tipoReserva;
    private String documentoOrigenTipo;
    private Long documentoOrigenId;
    private String documentoOrigenNumero;
    
    private BigDecimal cantidadReservada;
    private BigDecimal cantidadLiberada;
    private BigDecimal cantidadPendiente;
    
    private LocalDateTime fechaReserva;
    private LocalDateTime fechaVencimiento;
    private LocalDateTime fechaLiberacion;
    
    private EstadoReserva estado;
    private String estadoDescripcion;
    
    private Long usuarioReservaId;
    private String usuarioReservaNombre;
    private Long usuarioLiberacionId;
    private String usuarioLiberacionNombre;
    
    private String motivoReserva;
    private String motivoLiberacion;
    private String observaciones;
    
    // Alertas
    private Boolean vencida;
    private Boolean porVencer; // Menos de 24 horas
    
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    /**
     * Convertir Entity a DTO
     */
    public static ReservaStockDTO fromEntity(ReservaStock entity) {
        return ReservaStockDTO.builder()
            .id(entity.getId())
            .empresaId(entity.getEmpresaId())
            .stockId(entity.getStockId())
            .productoId(entity.getProductoId())
            .almacenId(entity.getAlmacenId())
            .tipoReserva(entity.getTipoReserva())
            .documentoOrigenTipo(entity.getDocumentoOrigenTipo())
            .documentoOrigenId(entity.getDocumentoOrigenId())
            .documentoOrigenNumero(entity.getDocumentoOrigenNumero())
            .cantidadReservada(entity.getCantidadReservada())
            .cantidadLiberada(entity.getCantidadLiberada())
            .cantidadPendiente(entity.getCantidadPendiente())
            .fechaReserva(entity.getFechaReserva())
            .fechaVencimiento(entity.getFechaVencimiento())
            .fechaLiberacion(entity.getFechaLiberacion())
            .estado(entity.getEstado())
            .estadoDescripcion(getEstadoDescripcion(entity.getEstado()))
            .usuarioReservaId(entity.getUsuarioReservaId())
            .usuarioLiberacionId(entity.getUsuarioLiberacionId())
            .motivoReserva(entity.getMotivoReserva())
            .motivoLiberacion(entity.getMotivoLiberacion())
            .observaciones(entity.getObservaciones())
            .vencida(entity.isVencida())
            .porVencer(entity.isPorVencer())
            .fechaCreacion(entity.getFechaCreacion())
            .fechaActualizacion(entity.getFechaActualizacion())
            .build();
    }

    /**
     * Obtener descripción del estado
     */
    private static String getEstadoDescripcion(EstadoReserva estado) {
        if (estado == null) return "";
        return switch (estado) {
            case ACTIVO -> "Activo";
            case LIBERADO -> "Liberado";
            case VENCIDO -> "Vencido";
            case CONSUMIDO -> "Consumido";
        };
    }
}
