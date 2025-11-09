package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad que representa un movimiento de inventario.
 * Registra todas las transacciones que afectan el stock de productos.
 * 
 * Tipos de movimiento:
 * - INGRESO: Entrada de mercancía (compras, devoluciones de clientes, producción)
 * - SALIDA: Salida de mercancía (ventas, devoluciones a proveedores, consumo)
 * - TRANSFERENCIA: Movimiento entre almacenes
 * - AJUSTE: Correcciones de inventario (ajustes por diferencias físicas)
 * 
 * @author Rede ERP
 */
@Entity
@Table(name = "movimientos_inventario", schema = "inventario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoInventario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Long idMovimiento;
    
    /**
     * ID de la empresa (multi-tenant)
     */
    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;
    
    /**
     * Tipo de movimiento
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimiento", nullable = false, length = 20)
    private TipoMovimiento tipoMovimiento;
    
    /**
     * Almacén de origen (para todos los movimientos)
     */
    @Column(name = "almacen_origen_id", nullable = false)
    private Long almacenOrigenId;
    
    /**
     * Almacén de destino (solo para TRANSFERENCIAS)
     */
    @Column(name = "almacen_destino_id")
    private Long almacenDestinoId;
    
    /**
     * Producto que se mueve
     */
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    
    /**
     * Cantidad del movimiento (siempre positiva)
     * - INGRESO: suma al stock
     * - SALIDA: resta del stock
     * - TRANSFERENCIA: resta de origen, suma a destino
     * - AJUSTE: puede sumar o restar según el stock_anterior
     */
    @Column(name = "cantidad", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidad;
    
    /**
     * Costo unitario del producto en este movimiento
     */
    @Column(name = "costo_unitario", precision = 10, scale = 2)
    private BigDecimal costoUnitario;
    
    /**
     * Costo total del movimiento (cantidad * costo_unitario)
     */
    @Column(name = "costo_total", precision = 12, scale = 2)
    private BigDecimal costoTotal;
    
    /**
     * Stock anterior del producto antes del movimiento
     */
    @Column(name = "stock_anterior", precision = 10, scale = 2)
    private BigDecimal stockAnterior;
    
    /**
     * Stock actual después del movimiento
     */
    @Column(name = "stock_actual", precision = 10, scale = 2)
    private BigDecimal stockActual;
    
    /**
     * Motivo del movimiento (descripción libre)
     */
    @Column(name = "motivo", length = 500)
    private String motivo;
    
    /**
     * Documento de referencia (factura, orden de compra, guía de remisión, etc.)
     */
    @Column(name = "documento_referencia", length = 50)
    private String documentoReferencia;
    
    /**
     * Tipo de documento de referencia (FACTURA, GUIA_REMISION, ORDEN_COMPRA, etc.)
     */
    @Column(name = "tipo_documento_referencia", length = 30)
    private String tipoDocumentoReferencia;
    
    /**
     * ID del lote (si el producto maneja lotes)
     */
    @Column(name = "lote_id")
    private Long loteId;
    
    /**
     * ID de la serie (si el producto maneja series)
     */
    @Column(name = "serie_id")
    private Long serieId;
    
    /**
     * Usuario que registró el movimiento
     */
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    
    /**
     * Fecha y hora del movimiento
     */
    @Column(name = "fecha_movimiento", nullable = false)
    private LocalDateTime fechaMovimiento;
    
    /**
     * Fecha de creación del registro
     */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    /**
     * Observaciones adicionales
     */
    @Column(name = "observaciones", length = 1000)
    private String observaciones;
    
    /**
     * Indica si el movimiento fue anulado
     */
    @Column(name = "anulado")
    @Builder.Default
    private Boolean anulado = false;
    
    /**
     * Fecha de anulación
     */
    @Column(name = "fecha_anulacion")
    private LocalDateTime fechaAnulacion;
    
    /**
     * Motivo de anulación
     */
    @Column(name = "motivo_anulacion", length = 500)
    private String motivoAnulacion;
    
    /**
     * Usuario que anuló el movimiento
     */
    @Column(name = "usuario_anulacion_id")
    private Long usuarioAnulacionId;
    
    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.fechaMovimiento == null) {
            this.fechaMovimiento = LocalDateTime.now();
        }
        if (this.anulado == null) {
            this.anulado = false;
        }
        // Calcular costo total si no está definido
        if (this.costoTotal == null && this.costoUnitario != null && this.cantidad != null) {
            this.costoTotal = this.costoUnitario.multiply(this.cantidad);
        }
    }
    
    /**
     * Enum para tipos de movimiento
     */
    public enum TipoMovimiento {
        INGRESO("Ingreso de mercancía"),
        SALIDA("Salida de mercancía"),
        TRANSFERENCIA("Transferencia entre almacenes"),
        AJUSTE("Ajuste de inventario");
        
        private final String descripcion;
        
        TipoMovimiento(String descripcion) {
            this.descripcion = descripcion;
        }
        
        public String getDescripcion() {
            return descripcion;
        }
    }
}
