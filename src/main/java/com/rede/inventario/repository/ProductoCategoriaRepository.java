package com.rede.inventario.repository;

import com.rede.inventario.entity.ProductoCategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoCategoriaRepository extends JpaRepository<ProductoCategoria, Long> {

    /**
     * Busca todas las categorías de un producto
     */
    List<ProductoCategoria> findByProductoIdOrderByOrdenAsc(Long productoId);

    /**
     * Busca todos los productos de una categoría
     */
    List<ProductoCategoria> findByCategoriaIdOrderByOrdenAsc(Long categoriaId);

    /**
     * Busca la categoría principal de un producto
     */
    Optional<ProductoCategoria> findByProductoIdAndEsPrincipalTrue(Long productoId);

    /**
     * Verifica si un producto ya tiene una categoría asignada
     */
    boolean existsByProductoIdAndCategoriaId(Long productoId, Long categoriaId);

    /**
     * Elimina todas las categorías de un producto
     */
    @Modifying
    @Query("DELETE FROM ProductoCategoria pc WHERE pc.productoId = :productoId")
    void deleteByProductoId(@Param("productoId") Long productoId);

    /**
     * Elimina una categoría específica de un producto
     */
    @Modifying
    @Query("DELETE FROM ProductoCategoria pc WHERE pc.productoId = :productoId AND pc.categoriaId = :categoriaId")
    void deleteByProductoIdAndCategoriaId(@Param("productoId") Long productoId, @Param("categoriaId") Long categoriaId);

    /**
     * Desactiva la categoría principal anterior antes de asignar una nueva
     */
    @Modifying
    @Query("UPDATE ProductoCategoria pc SET pc.esPrincipal = false WHERE pc.productoId = :productoId AND pc.esPrincipal = true")
    void clearPrincipalCategory(@Param("productoId") Long productoId);

    /**
     * Remueve el flag de principal de todas las categorías de un producto
     */
    @Modifying
    @Query("UPDATE ProductoCategoria pc SET pc.esPrincipal = false WHERE pc.productoId = :productoId")
    void removePrincipalFlag(@Param("productoId") Long productoId);

    /**
     * Encuentra una relación específica producto-categoría
     */
    Optional<ProductoCategoria> findByProductoIdAndCategoriaId(Long productoId, Long categoriaId);

    /**
     * Cuenta cuántos productos tiene una categoría
     */
    long countByCategoriaId(Long categoriaId);
}
