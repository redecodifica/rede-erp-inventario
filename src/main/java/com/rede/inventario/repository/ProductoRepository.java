package com.rede.inventario.repository;

import com.rede.inventario.entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Buscar por empresa
    List<Producto> findByEmpresaIdAndEstado(Long empresaId, String estado);
    
    Page<Producto> findByEmpresaId(Long empresaId, Pageable pageable);
    
    Page<Producto> findByEmpresaIdAndEstado(Long empresaId, String estado, Pageable pageable);

    // Buscar por SKU único en empresa
    Optional<Producto> findByEmpresaIdAndSku(Long empresaId, String sku);

    // DESHABILITADO: Buscar por categoría (ahora se usa producto_categorias)
    // List<Producto> findByEmpresaIdAndCategoriaIdAndEstado(
    //         Long empresaId, Long categoriaId, String estado);

    // Búsqueda por nombre, SKU o código de barras (like)
    @Query("SELECT p FROM Producto p WHERE p.empresaId = :empresaId " +
            "AND p.estado = 'ACTIVO' " +
            "AND (LOWER(p.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%')) " +
            "OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :busqueda, '%')) " +
            "OR LOWER(p.codigoBarras) LIKE LOWER(CONCAT('%', :busqueda, '%')))")
    Page<Producto> buscarProductos(
            @Param("empresaId") Long empresaId,
            @Param("busqueda") String busqueda,
            Pageable pageable);

    // Productos con stock bajo
    @Query("SELECT p FROM Producto p " +
            "JOIN Stock s ON s.productoId = p.id " +
            "WHERE p.empresaId = :empresaId AND p.estado = 'ACTIVO' " +
            "AND s.cantidadFisica < p.stockMinimo")
    List<Producto> findProductosStockBajo(@Param("empresaId") Long empresaId);

    // Verificar si existe SKU
    boolean existsByEmpresaIdAndSku(Long empresaId, String sku);

    // Contar productos por marca
    long countByMarcaId(Long marcaId);

    // Contar productos por unidad de medida (unidad de venta)
    long countByUnidadVentaId(Long unidadVentaId);
}
