package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 🏷️ Entity: Lote
 * Representa un lote de productos con trazabilidad completa
 */
@Entity
@Table(name = "lotes", indexes = {
    @Index(name = "idx_lote_codigo", columnList = "codigo_lote"),
    @Index(name = "idx_lote_producto", columnList = "producto_id"),
    @Index(name = "idx_lote_empresa", columnList = "empresa_id"),
    @Index(name = "idx_lote_vencimiento", columnList = "fecha_vencimiento"),
    @Index(name = "idx_lote_estado", columnList = "estado")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Lote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lote")
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(name = "codigo_lote", nullable = false, length = 50, unique = true)
    private String codigoLote; // Ej: LOT-2024-001, BATCH-20241109-001

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(name = "almacen_id", nullable = false)
    private Long almacenId;

    // Proveedor (opcional)
    @Column(name = "proveedor_id")
    private Long proveedorId;

    @Column(name = "proveedor_nombre", length = 200)
    private String proveedorNombre;

    @Column(name = "numero_factura_proveedor", length = 50)
    private String numeroFacturaProveedor;

    // Cantidades
    @Column(name = "cantidad_inicial", nullable = false, precision = 15, scale = 4)
    private BigDecimal cantidadInicial; // Cantidad original del lote

    @Column(name = "cantidad_actual", nullable = false, precision = 15, scale = 4)
    private BigDecimal cantidadActual; // Cantidad disponible actual

    @Column(name = "cantidad_reservada", precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal cantidadReservada = BigDecimal.ZERO;

    @Column(name = "cantidad_disponible", precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal cantidadDisponible = BigDecimal.ZERO; // actual - reservada

    // Fechas
    @Column(name = "fecha_fabricacion")
    private LocalDate fechaFabricacion;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "fecha_ingreso", nullable = false)
    @Builder.Default
    private LocalDateTime fechaIngreso = LocalDateTime.now();

    // Costos
    @Column(name = "costo_unitario", precision = 15, scale = 4)
    private BigDecimal costoUnitario;

    @Column(name = "costo_total", precision = 15, scale = 4)
    private BigDecimal costoTotal;

    // Estado del lote
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    @Builder.Default
    private EstadoLote estado = EstadoLote.ACTIVO;

    // Trazabilidad
    @Column(name = "documento_origen_tipo", length = 50)
    private String documentoOrigenTipo; // Ej: COMPRA, PRODUCCION, TRANSFERENCIA

    @Column(name = "documento_origen_id")
    private Long documentoOrigenId;

    @Column(name = "documento_origen_numero", length = 50)
    private String documentoOrigenNumero;

    // Observaciones y alertas
    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Column(name = "alertas", length = 200)
    private String alertas; // Ej: "PRÓXIMO A VENCER", "VENCIDO", "BAJO STOCK"

    // Auditoria
    @Column(name = "usuario_creacion_id", nullable = false)
    private Long usuarioCreacionId;

    @Column(name = "usuario_creacion_nombre", length = 100)
    private String usuarioCreacionNombre;

    @Column(name = "fecha_creacion", nullable = false)
    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    /**
     * Enum: Estado del Lote
     */
    public enum EstadoLote {
        ACTIVO,      // Lote activo con stock
        AGOTADO,     // Sin stock disponible
        VENCIDO,     // Fecha de vencimiento superada
        BLOQUEADO,   // Bloqueado por calidad u otra razón
        RETIRADO     // Retirado del mercado
    }

    /**
     * Calcular días hasta vencimiento
     */
    public Long diasHastaVencimiento() {
        if (fechaVencimiento == null) {
            return null;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }

    /**
     * Verificar si está vencido
     */
    public boolean estaVencido() {
        if (fechaVencimiento == null) {
            return false;
        }
        return LocalDate.now().isAfter(fechaVencimiento);
    }

    /**
     * Verificar si está próximo a vencer (menos de 30 días)
     */
    public boolean proximoAVencer() {
        Long dias = diasHastaVencimiento();
        return dias != null && dias > 0 && dias <= 30;
    }

    /**
     * Actualizar cantidad disponible (actual - reservada)
     */
    @PrePersist
    @PreUpdate
    public void calcularDisponible() {
        if (cantidadReservada == null) {
            cantidadReservada = BigDecimal.ZERO;
        }
        cantidadDisponible = cantidadActual.subtract(cantidadReservada);
        
        // Actualizar estado automáticamente
        if (cantidadActual.compareTo(BigDecimal.ZERO) == 0) {
            estado = EstadoLote.AGOTADO;
        } else if (estaVencido()) {
            estado = EstadoLote.VENCIDO;
        } else if (estado == EstadoLote.AGOTADO && cantidadActual.compareTo(BigDecimal.ZERO) > 0) {
            estado = EstadoLote.ACTIVO;
        }
    }
}
