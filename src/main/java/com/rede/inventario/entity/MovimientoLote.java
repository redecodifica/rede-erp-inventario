package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 📝 Entity: Movimiento de Lote
 * Registra cada movimiento (entrada/salida) de un lote para trazabilidad completa
 */
@Entity
@Table(name = "movimientos_lote", indexes = {
    @Index(name = "idx_movlote_lote", columnList = "lote_id"),
    @Index(name = "idx_movlote_tipo", columnList = "tipo_movimiento"),
    @Index(name = "idx_movlote_fecha", columnList = "fecha_movimiento"),
    @Index(name = "idx_movlote_documento", columnList = "documento_tipo, documento_numero")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoLote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(name = "lote_id", nullable = false)
    private Long loteId;

    @Column(name = "codigo_lote", nullable = false, length = 50)
    private String codigoLote;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(name = "almacen_id", nullable = false)
    private Long almacenId;

    // Tipo de movimiento
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimiento", nullable = false, length = 30)
    private TipoMovimientoLote tipoMovimiento;

    // Cantidad
    @Column(name = "cantidad", nullable = false, precision = 15, scale = 4)
    private BigDecimal cantidad;

    @Column(name = "cantidad_antes", precision = 15, scale = 4)
    private BigDecimal cantidadAntes; // Stock del lote antes del movimiento

    @Column(name = "cantidad_despues", precision = 15, scale = 4)
    private BigDecimal cantidadDespues; // Stock del lote después del movimiento

    // Documento origen
    @Column(name = "documento_tipo", length = 50)
    private String documentoTipo; // Ej: VENTA, COMPRA, TRANSFERENCIA, AJUSTE

    @Column(name = "documento_id")
    private Long documentoId;

    @Column(name = "documento_numero", length = 50)
    private String documentoNumero;

    // Destino (para salidas)
    @Column(name = "cliente_id")
    private Long clienteId;

    @Column(name = "cliente_nombre", length = 200)
    private String clienteNombre;

    @Column(name = "almacen_destino_id")
    private Long almacenDestinoId;

    @Column(name = "almacen_destino_nombre", length = 100)
    private String almacenDestinoNombre;

    // Observaciones
    @Column(name = "observaciones", length = 500)
    private String observaciones;

    // Fecha y auditoría
    @Column(name = "fecha_movimiento", nullable = false)
    @Builder.Default
    private LocalDateTime fechaMovimiento = LocalDateTime.now();

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "usuario_nombre", length = 100)
    private String usuarioNombre;

    /**
     * Enum: Tipos de Movimiento de Lote
     */
    public enum TipoMovimientoLote {
        ENTRADA_COMPRA,          // Ingreso por compra
        ENTRADA_PRODUCCION,      // Ingreso por producción
        ENTRADA_TRANSFERENCIA,   // Ingreso por transferencia de otro almacén
        ENTRADA_DEVOLUCION,      // Devolución de cliente
        ENTRADA_AJUSTE,          // Ajuste positivo
        
        SALIDA_VENTA,            // Salida por venta
        SALIDA_TRANSFERENCIA,    // Salida por transferencia a otro almacén
        SALIDA_PRODUCCION,       // Salida como materia prima
        SALIDA_MERMA,            // Pérdida por merma
        SALIDA_VENCIMIENTO,      // Retiro por vencimiento
        SALIDA_AJUSTE            // Ajuste negativo
    }
}
