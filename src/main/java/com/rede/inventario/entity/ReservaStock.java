package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity: Reserva de Stock
 * Gestiona las reservas de inventario para ventas, producción, transferencias, etc.
 */
@Entity
@Table(name = "reservas_stock", schema = "inventario")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservaStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(name = "stock_id", nullable = false)
    private Long stockId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(name = "almacen_id", nullable = false)
    private Long almacenId;

    // Tipo de reserva
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_reserva", nullable = false, length = 30)
    private TipoReserva tipoReserva;

    @Column(name = "documento_origen_tipo", length = 50)
    private String documentoOrigenTipo;

    @Column(name = "documento_origen_id")
    private Long documentoOrigenId;

    @Column(name = "documento_origen_numero", length = 50)
    private String documentoOrigenNumero;

    // Cantidades
    @Column(name = "cantidad_reservada", nullable = false, precision = 18, scale = 4)
    private BigDecimal cantidadReservada;

    @Builder.Default
    @Column(name = "cantidad_liberada", nullable = false, precision = 18, scale = 4)
    private BigDecimal cantidadLiberada = BigDecimal.ZERO;

    // cantidad_pendiente es calculado en BD, no mapeamos

    // Fechas
    @Column(name = "fecha_reserva", nullable = false)
    private LocalDateTime fechaReserva;

    @Column(name = "fecha_vencimiento")
    private LocalDateTime fechaVencimiento;

    @Column(name = "fecha_liberacion")
    private LocalDateTime fechaLiberacion;

    // Estado
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoReserva estado = EstadoReserva.ACTIVO;

    // Usuarios
    @Column(name = "usuario_reserva_id", nullable = false)
    private Long usuarioReservaId;

    @Column(name = "usuario_liberacion_id")
    private Long usuarioLiberacionId;

    // Observaciones
    @Column(name = "motivo_reserva", length = 200)
    private String motivoReserva;

    @Column(name = "motivo_liberacion", length = 200)
    private String motivoLiberacion;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    // Auditoría
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
        if (fechaReserva == null) {
            fechaReserva = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }

    /**
     * Tipos de reserva
     */
    public enum TipoReserva {
        VENTA,          // Reserva para pedido de venta
        PRODUCCION,     // Reserva para orden de producción
        TRASLADO,       // Reserva para guía de remisión/transferencia
        OTRO            // Otros tipos de reserva
    }

    /**
     * Estados de la reserva
     */
    public enum EstadoReserva {
        ACTIVO,         // Reserva activa
        LIBERADO,       // Reserva cancelada/liberada manualmente
        VENCIDO,        // Reserva expirada por fecha de vencimiento
        CONSUMIDO       // Reserva consumida (se usó el stock)
    }

    /**
     * Calcula la cantidad pendiente de liberar
     */
    @Transient
    public BigDecimal getCantidadPendiente() {
        if (cantidadReservada == null) return BigDecimal.ZERO;
        if (cantidadLiberada == null) return cantidadReservada;
        return cantidadReservada.subtract(cantidadLiberada);
    }

    /**
     * Verifica si la reserva está vencida
     */
    @Transient
    public boolean isVencida() {
        return fechaVencimiento != null 
            && LocalDateTime.now().isAfter(fechaVencimiento)
            && estado == EstadoReserva.ACTIVO;
    }

    /**
     * Verifica si la reserva está por vencer (menos de 24 horas)
     */
    @Transient
    public boolean isPorVencer() {
        return fechaVencimiento != null
            && LocalDateTime.now().plusHours(24).isAfter(fechaVencimiento)
            && estado == EstadoReserva.ACTIVO;
    }
}
