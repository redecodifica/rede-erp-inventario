package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity: Ajuste de Conteo
 * Representa los ajustes generados automáticamente después de aprobar un conteo
 */
@Entity
@Table(name = "conteo_ajustes", schema = "inventario")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConteoAjuste {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ajuste")
    private Long id;

    @Column(name = "conteo_id", nullable = false)
    private Long conteoId;

    @Column(name = "movimiento_id")
    private Long movimientoId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(name = "cantidad_ajuste", nullable = false, precision = 12, scale = 2)
    private BigDecimal cantidadAjuste;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_ajuste", nullable = false, length = 20)
    private TipoAjuste tipoAjuste;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "usuario_creacion_id", nullable = false)
    private Long usuarioCreacionId;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
    }

    // ========== ENUMS ==========

    public enum TipoAjuste {
        POSITIVO,   // Aumenta stock (sobrante)
        NEGATIVO    // Disminuye stock (faltante)
    }
}
