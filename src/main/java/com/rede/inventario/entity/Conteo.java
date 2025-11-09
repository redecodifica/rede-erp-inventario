package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity: Conteo de Inventario Físico
 * Representa una sesión de conteo de inventario
 */
@Entity
@Table(name = "conteos", schema = "inventario")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conteo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_conteo")
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(name = "codigo", nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "almacen_id", nullable = false)
    private Long almacenId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_conteo", nullable = false, length = 20)
    private TipoConteo tipoConteo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoConteo estado;

    @Column(name = "fecha_planificada", nullable = false)
    private LocalDateTime fechaPlanificada;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @Column(name = "fecha_aprobacion")
    private LocalDateTime fechaAprobacion;

    @Column(name = "usuario_creacion_id", nullable = false)
    private Long usuarioCreacionId;

    @Column(name = "usuario_responsable_id", nullable = false)
    private Long usuarioResponsableId;

    @Column(name = "usuario_aprobacion_id")
    private Long usuarioAprobacionId;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "motivo_rechazo", columnDefinition = "TEXT")
    private String motivoRechazo;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
        if (estado == null) {
            estado = EstadoConteo.PLANIFICADO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }

    // ========== ENUMS ==========

    public enum TipoConteo {
        TOTAL,      // Todo el almacén
        CICLICO,    // Conteo rotativo por categorías
        SELECTIVO   // Productos específicos
    }

    public enum EstadoConteo {
        PLANIFICADO,    // Creado, pendiente de iniciar
        EN_PROCESO,     // Se está realizando el conteo
        FINALIZADO,     // Conteo terminado, pendiente de aprobación
        APROBADO,       // Aprobado, ajustes aplicados
        RECHAZADO       // Rechazado, no se aplicaron ajustes
    }
}
