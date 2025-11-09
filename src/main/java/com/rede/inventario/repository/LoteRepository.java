package com.rede.inventario.repository;

import com.rede.inventario.entity.Lote;
import com.rede.inventario.entity.Lote.EstadoLote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 🏷️ Repository: Lotes
 */
@Repository
public interface LoteRepository extends JpaRepository<Lote, Long> {

    /**
     * Buscar lote por código y empresa
     */
    Optional<Lote> findByCodigoLoteAndEmpresaId(String codigoLote, Long empresaId);

    /**
     * Buscar lote por ID y empresa
     */
    Optional<Lote> findByIdAndEmpresaId(Long id, Long empresaId);

    /**
     * Listar lotes de un producto
     */
    List<Lote> findByProductoIdAndEmpresaIdOrderByFechaVencimientoAsc(Long productoId, Long empresaId);

    /**
     * Listar lotes de un almacén
     */
    Page<Lote> findByAlmacenIdAndEmpresaId(Long almacenId, Long empresaId, Pageable pageable);

    /**
     * Listar lotes por estado
     */
    Page<Lote> findByEstadoAndEmpresaId(EstadoLote estado, Long empresaId, Pageable pageable);

    /**
     * Listar lotes activos con stock disponible de un producto (para FEFO)
     */
    @Query("""
        SELECT l FROM Lote l
        WHERE l.productoId = :productoId
        AND l.almacenId = :almacenId
        AND l.empresaId = :empresaId
        AND l.estado = 'ACTIVO'
        AND l.cantidadDisponible > 0
        ORDER BY l.fechaVencimiento ASC, l.fechaIngreso ASC
    """)
    List<Lote> findLotesDisponiblesParaConsumo(
        @Param("productoId") Long productoId,
        @Param("almacenId") Long almacenId,
        @Param("empresaId") Long empresaId
    );

    /**
     * Lotes próximos a vencer (menos de X días)
     */
    @Query("""
        SELECT l FROM Lote l
        WHERE l.empresaId = :empresaId
        AND l.estado = 'ACTIVO'
        AND l.cantidadActual > 0
        AND l.fechaVencimiento IS NOT NULL
        AND l.fechaVencimiento <= :fechaLimite
        ORDER BY l.fechaVencimiento ASC
    """)
    List<Lote> findLotesProximosAVencer(
        @Param("empresaId") Long empresaId,
        @Param("fechaLimite") LocalDate fechaLimite
    );

    /**
     * Lotes vencidos
     */
    @Query("""
        SELECT l FROM Lote l
        WHERE l.empresaId = :empresaId
        AND l.fechaVencimiento < :fechaActual
        AND l.cantidadActual > 0
        ORDER BY l.fechaVencimiento ASC
    """)
    List<Lote> findLotesVencidos(
        @Param("empresaId") Long empresaId,
        @Param("fechaActual") LocalDate fechaActual
    );

    /**
     * Buscar lotes con stock bajo (cantidad actual < cantidad mínima)
     */
    @Query("""
        SELECT l FROM Lote l
        WHERE l.empresaId = :empresaId
        AND l.estado = 'ACTIVO'
        AND l.cantidadActual < :cantidadMinima
        ORDER BY l.cantidadActual ASC
    """)
    List<Lote> findLotesBajoStock(
        @Param("empresaId") Long empresaId,
        @Param("cantidadMinima") BigDecimal cantidadMinima
    );

    /**
     * Valor total de lotes activos
     */
    @Query("""
        SELECT COALESCE(SUM(l.costoTotal), 0)
        FROM Lote l
        WHERE l.empresaId = :empresaId
        AND l.estado = 'ACTIVO'
    """)
    BigDecimal calcularValorTotalLotesActivos(@Param("empresaId") Long empresaId);

    /**
     * Contar lotes por estado
     */
    @Query("""
        SELECT l.estado, COUNT(l)
        FROM Lote l
        WHERE l.empresaId = :empresaId
        GROUP BY l.estado
    """)
    List<Object[]> contarLotesPorEstado(@Param("empresaId") Long empresaId);

    /**
     * Búsqueda general de lotes
     */
    @Query("""
        SELECT l FROM Lote l
        WHERE l.empresaId = :empresaId
        AND (
            LOWER(l.codigoLote) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(l.proveedorNombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(l.numeroFacturaProveedor) LIKE LOWER(CONCAT('%', :busqueda, '%'))
        )
        ORDER BY l.fechaIngreso DESC
    """)
    Page<Lote> buscarLotes(
        @Param("empresaId") Long empresaId,
        @Param("busqueda") String busqueda,
        Pageable pageable
    );

    /**
     * Verificar si existe código de lote
     */
    boolean existsByCodigoLoteAndEmpresaId(String codigoLote, Long empresaId);
}
