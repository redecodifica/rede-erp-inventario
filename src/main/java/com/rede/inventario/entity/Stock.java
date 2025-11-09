package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity: Stock
 * Control de existencias por almacén y producto
 */
@Entity
@Table(name = "stock", schema = "inventario",
       uniqueConstraints = @UniqueConstraint(columnNames = {"almacen_id", "producto_id"}))
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_stock")
    private Long id;

    @Column(name = "almacen_id", nullable = false)
    private Long almacenId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(name = "cantidad_fisica", precision = 18, scale = 4, nullable = false)
    private BigDecimal cantidadFisica = BigDecimal.ZERO;

    @Column(name = "cantidad_reservada", precision = 18, scale = 4)
    private BigDecimal cantidadReservada = BigDecimal.ZERO;

    @Column(name = "cantidad_disponible", precision = 18, scale = 4, insertable = false, updatable = false)
    private BigDecimal cantidadDisponible = BigDecimal.ZERO;

    @Column(name = "costo_unitario", precision = 18, scale = 4)
    private BigDecimal costoUnitario = BigDecimal.ZERO;
    
    @Column(name = "costo_total", precision = 18, scale = 4, insertable = false, updatable = false)
    private BigDecimal costoTotal = BigDecimal.ZERO;

    @Column(name = "ubicacion_id")
    private Long ubicacionId;

    @Column(name = "lote_id")
    private Long loteId;
    
    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @LastModifiedDate
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaUltimaActualizacion;
    
    // ===== MÉTODOS DE COMPATIBILIDAD =====
    
    /**
     * Alias para cantidadFisica (compatibilidad con código legacy)
     */
    @Transient
    public BigDecimal getCantidadActual() {
        return cantidadFisica;
    }
    
    public void setCantidadActual(BigDecimal cantidadActual) {
        this.cantidadFisica = cantidadActual;
    }
}
