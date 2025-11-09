package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad para Unidades de Medida SUNAT
 * Catálogo de códigos estándar para facturación electrónica
 */
@Entity
@Table(name = "unidades_medida", schema = "inventario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnidadMedida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_unidad")
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(name = "codigo_sunat", length = 10, nullable = false)
    private String codigo;

    @Column(name = "codigo_interno", length = 10)
    private String codigoInterno;

    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "simbolo", length = 10, nullable = false)
    private String simbolo;

    @Column(name = "tipo", length = 20, nullable = false)
    private String tipo;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
        if (activo == null) {
            activo = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }
}
