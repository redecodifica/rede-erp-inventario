package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Relación muchos-a-muchos entre Productos y Categorías
 * Permite que un producto pertenezca a múltiples categorías (e-commerce)
 */
@Entity
@Table(name = "producto_categorias", schema = "inventario",
       uniqueConstraints = @UniqueConstraint(columnNames = {"producto_id", "categoria_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoCategoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto_categoria")
    private Long id;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(name = "categoria_id", nullable = false)
    private Long categoriaId;

    @Column(name = "es_principal", nullable = false)
    private Boolean esPrincipal = false;

    @Column(name = "orden")
    private Integer orden = 0;

    @Column(name = "fecha_asignacion", nullable = false)
    private LocalDateTime fechaAsignacion = LocalDateTime.now();
}
