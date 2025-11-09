package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity: Detalle de Conteo
 * Representa cada producto contado en una sesión de conteo
 */
@Entity
@Table(name = "conteo_detalle", schema = "inventario")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConteoDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_conteo_detalle")
    private Long id;

    @Column(name = "conteo_id", nullable = false)
    private Long conteoId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    // Campos transitorios (no se guardan en BD, solo para respuesta JSON)
    @Transient
    private String productoNombre;

    @Transient
    private String productoSku;

    @Column(name = "cantidad_sistema", nullable = false, precision = 12, scale = 2)
    private BigDecimal cantidadSistema;

    @Column(name = "cantidad_contada", precision = 12, scale = 2)
    private BigDecimal cantidadContada;

    @Column(name = "diferencia", precision = 12, scale = 2)
    private BigDecimal diferencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoDetalle estado;

    @Column(name = "usuario_conteo_id")
    private Long usuarioConteoId;

    @Column(name = "fecha_conteo")
    private LocalDateTime fechaConteo;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
        if (estado == null) {
            estado = EstadoDetalle.PENDIENTE;
        }
        if (cantidadSistema == null) {
            cantidadSistema = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
        calcularDiferencia();
    }

    /**
     * Calcula la diferencia entre cantidad contada y sistema
     */
    public void calcularDiferencia() {
        if (cantidadContada != null && cantidadSistema != null) {
            diferencia = cantidadContada.subtract(cantidadSistema);
        } else {
            diferencia = null;
        }
    }

    // ========== ENUMS ==========

    public enum EstadoDetalle {
        PENDIENTE,  // Aún no se ha contado
        CONTADO,    // Ya se contó físicamente
        APROBADO    // Aprobado para ajuste
    }
}
