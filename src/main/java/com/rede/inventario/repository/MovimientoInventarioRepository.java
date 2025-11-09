package com.rede.inventario.repository;

import com.rede.inventario.entity.MovimientoInventario;
import com.rede.inventario.entity.MovimientoInventario.TipoMovimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para MovimientoInventario
 * 
 * @author Rede ERP
 */
@Repository
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
    
    /**
     * Buscar movimientos por empresa y filtros opcionales
     */
    @Query("SELECT m FROM MovimientoInventario m " +
           "WHERE m.empresaId = :empresaId " +
           "AND (CAST(:productoId AS long) IS NULL OR m.productoId = :productoId) " +
           "AND (CAST(:almacenId AS long) IS NULL OR m.almacenOrigenId = :almacenId OR m.almacenDestinoId = :almacenId) " +
           "AND (CAST(:tipoMovimiento AS string) IS NULL OR m.tipoMovimiento = :tipoMovimiento) " +
           "AND (CAST(:anulado AS boolean) IS NULL OR m.anulado = :anulado) " +
           "AND (CAST(:fechaDesde AS timestamp) IS NULL OR m.fechaMovimiento >= :fechaDesde) " +
           "AND (CAST(:fechaHasta AS timestamp) IS NULL OR m.fechaMovimiento <= :fechaHasta) " +
           "ORDER BY m.fechaMovimiento DESC, m.idMovimiento DESC")
    Page<MovimientoInventario> buscarMovimientos(
            @Param("empresaId") Long empresaId,
            @Param("productoId") Long productoId,
            @Param("almacenId") Long almacenId,
            @Param("tipoMovimiento") TipoMovimiento tipoMovimiento,
            @Param("anulado") Boolean anulado,
            @Param("fechaDesde") LocalDateTime fechaDesde,
            @Param("fechaHasta") LocalDateTime fechaHasta,
            Pageable pageable
    );
    
    /**
     * Buscar movimientos por producto (para Kardex)
     */
    @Query("SELECT m FROM MovimientoInventario m " +
           "WHERE m.empresaId = :empresaId " +
           "AND m.productoId = :productoId " +
           "AND m.anulado = false " +
           "AND (:almacenId IS NULL OR m.almacenOrigenId = :almacenId) " +
           "AND (:fechaDesde IS NULL OR m.fechaMovimiento >= :fechaDesde) " +
           "AND (:fechaHasta IS NULL OR m.fechaMovimiento <= :fechaHasta) " +
           "ORDER BY m.fechaMovimiento ASC, m.idMovimiento ASC")
    List<MovimientoInventario> obtenerKardexProducto(
            @Param("empresaId") Long empresaId,
            @Param("productoId") Long productoId,
            @Param("almacenId") Long almacenId,
            @Param("fechaDesde") LocalDateTime fechaDesde,
            @Param("fechaHasta") LocalDateTime fechaHasta
    );
    
    /**
     * Contar movimientos por tipo para un producto
     */
    @Query("SELECT COUNT(m) FROM MovimientoInventario m " +
           "WHERE m.empresaId = :empresaId " +
           "AND m.productoId = :productoId " +
           "AND m.tipoMovimiento = :tipoMovimiento " +
           "AND m.anulado = false")
    Long contarMovimientosPorTipo(
            @Param("empresaId") Long empresaId,
            @Param("productoId") Long productoId,
            @Param("tipoMovimiento") TipoMovimiento tipoMovimiento
    );
    
    /**
     * Obtener último movimiento de un producto en un almacén
     */
    @Query("SELECT m FROM MovimientoInventario m " +
           "WHERE m.empresaId = :empresaId " +
           "AND m.productoId = :productoId " +
           "AND m.almacenOrigenId = :almacenId " +
           "AND m.anulado = false " +
           "ORDER BY m.fechaMovimiento DESC, m.idMovimiento DESC")
    List<MovimientoInventario> obtenerUltimosMovimientos(
            @Param("empresaId") Long empresaId,
            @Param("productoId") Long productoId,
            @Param("almacenId") Long almacenId,
            Pageable pageable
    );
    
    /**
     * Buscar movimientos por documento de referencia
     */
    @Query("SELECT m FROM MovimientoInventario m " +
           "WHERE m.empresaId = :empresaId " +
           "AND m.documentoReferencia = :documentoReferencia " +
           "AND m.anulado = false " +
           "ORDER BY m.fechaMovimiento DESC")
    List<MovimientoInventario> buscarPorDocumento(
            @Param("empresaId") Long empresaId,
            @Param("documentoReferencia") String documentoReferencia
    );
    
    /**
     * Obtener estadísticas de movimientos por tipo en un rango de fechas
     */
    @Query("SELECT m.tipoMovimiento, COUNT(m), SUM(m.cantidad) " +
           "FROM MovimientoInventario m " +
           "WHERE m.empresaId = :empresaId " +
           "AND m.anulado = false " +
           "AND m.fechaMovimiento BETWEEN :fechaDesde AND :fechaHasta " +
           "GROUP BY m.tipoMovimiento")
    List<Object[]> obtenerEstadisticasPorTipo(
            @Param("empresaId") Long empresaId,
            @Param("fechaDesde") LocalDateTime fechaDesde,
            @Param("fechaHasta") LocalDateTime fechaHasta
    );

    /**
     * Obtener TODOS los movimientos ordenados por fecha ASC
     * (para regenerar Kardex)
     */
    List<MovimientoInventario> findAllByOrderByFechaMovimientoAsc();
    
    /**
     * Buscar movimientos después de una fecha (para reportes)
     */
    List<MovimientoInventario> findByFechaMovimientoAfter(LocalDateTime fecha);
}
