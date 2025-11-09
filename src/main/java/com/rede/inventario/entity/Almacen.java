package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entity: Almacenes
 * Gestión de almacenes físicos por establecimiento
 */
@Entity
@Table(name = "almacenes", schema = "inventario")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Almacen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_almacen")
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(name = "establecimiento_id", nullable = false)
    private Long establecimientoId; // Referencia a CoreHub

    @Column(nullable = false, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "tipo_almacen", nullable = false, length = 30)
    private String tipoAlmacen; // PRINCIPAL, TRANSITO, CONSIGNACION, PRODUCCION, DEVOLUCIONES

    @Column(length = 250)
    private String direccion;

    @Column(length = 20)
    private String telefono;

    @Column(name = "responsable_nombre", length = 100)
    private String responsableNombre;

    @Column(name = "responsable_id")
    private Long responsableId; // Usuario de CoreHub

    @Column(name = "es_principal", nullable = false)
    private Boolean esPrincipal = false;

    @Column(nullable = false)
    private Boolean activo = true;

    @CreatedDate
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @LastModifiedDate
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;
}
