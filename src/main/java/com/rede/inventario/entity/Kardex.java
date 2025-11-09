package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity: Kardex
 * Registro histórico de movimientos de inventario
 */
@Entity
@Table(name = "kardex", schema = "inventario",
       indexes = {
           @Index(name = "idx_kardex_producto", columnList = "producto_id"),
           @Index(name = "idx_kardex_almacen", columnList = "almacen_id"),
           @Index(name = "idx_kardex_fecha", columnList = "fecha_movimiento")
       })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Kardex {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_kardex")
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(name = "almacen_id", nullable = false)
    private Long almacenId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(name = "movimiento_inventario_id")
    private Long movimientoInventarioId;

    @Column(name = "tipo_movimiento", length = 20, nullable = false)
    private String tipoMovimiento; // INGRESO, SALIDA, AJUSTE, TRANSFERENCIA

    @Column(name = "tipo_operacion", length = 50)
    private String tipoOperacion; // COMPRA, VENTA, DEVOLUCION, PRODUCCION, etc.

    @Column(name = "fecha_movimiento", nullable = false)
    private LocalDateTime fechaMovimiento;

    // Cantidades
    @Column(name = "cantidad_entrada", precision = 10, scale = 2)
    private BigDecimal cantidadEntrada = BigDecimal.ZERO;

    @Column(name = "cantidad_salida", precision = 10, scale = 2)
    private BigDecimal cantidadSalida = BigDecimal.ZERO;

    @Column(name = "cantidad_saldo", precision = 10, scale = 2)
    private BigDecimal cantidadSaldo;

    // Costos (método PEPS/Promedio)
    @Column(name = "costo_unitario", precision = 10, scale = 2)
    private BigDecimal costoUnitario;

    @Column(name = "costo_entrada", precision = 10, scale = 2)
    private BigDecimal costoEntrada;

    @Column(name = "costo_salida", precision = 10, scale = 2)
    private BigDecimal costoSalida;

    @Column(name = "costo_saldo", precision = 10, scale = 2)
    private BigDecimal costoSaldo;

    @Column(name = "numero_documento", length = 50)
    private String numeroDocumento;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @CreatedDate
    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "usuario_id")
    private Long usuarioId;
}
