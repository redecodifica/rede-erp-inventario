package com.rede.inventario.repository;

import com.rede.inventario.entity.MovimientoLote;
import com.rede.inventario.entity.MovimientoLote.TipoMovimientoLote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 📝 Repository: Movimientos de Lote
 */
@Repository
public interface MovimientoLoteRepository extends JpaRepository<MovimientoLote, Long> {

    /**
     * Listar movimientos de un lote
     */
    Page<MovimientoLote> findByLoteIdAndEmpresaIdOrderByFechaMovimientoDesc(
        Long loteId,
        Long empresaId,
        Pageable pageable
    );

    /**
     * Listar movimientos de un producto
     */
    Page<MovimientoLote> findByProductoIdAndEmpresaIdOrderByFechaMovimientoDesc(
        Long productoId,
        Long empresaId,
        Pageable pageable
    );

    /**
     * Trazabilidad Forward: ¿A dónde fue este lote?
     * Buscar todos los movimientos de SALIDA del lote
     */
    @Query("""
        SELECT m FROM MovimientoLote m
        WHERE m.loteId = :loteId
        AND m.empresaId = :empresaId
        AND m.tipoMovimiento IN ('SALIDA_VENTA', 'SALIDA_TRANSFERENCIA', 'SALIDA_PRODUCCION')
        ORDER BY m.fechaMovimiento ASC
    """)
    List<MovimientoLote> trazabilidadForward(
        @Param("loteId") Long loteId,
        @Param("empresaId") Long empresaId
    );

    /**
     * Trazabilidad Backward: ¿De dónde vino este lote?
     * Buscar todos los movimientos de ENTRADA del lote
     */
    @Query("""
        SELECT m FROM MovimientoLote m
        WHERE m.loteId = :loteId
        AND m.empresaId = :empresaId
        AND m.tipoMovimiento IN ('ENTRADA_COMPRA', 'ENTRADA_PRODUCCION', 'ENTRADA_TRANSFERENCIA')
        ORDER BY m.fechaMovimiento ASC
    """)
    List<MovimientoLote> trazabilidadBackward(
        @Param("loteId") Long loteId,
        @Param("empresaId") Long empresaId
    );

    /**
     * Movimientos por tipo
     */
    Page<MovimientoLote> findByTipoMovimientoAndEmpresaIdOrderByFechaMovimientoDesc(
        TipoMovimientoLote tipoMovimiento,
        Long empresaId,
        Pageable pageable
    );

    /**
     * Movimientos por rango de fechas
     */
    @Query("""
        SELECT m FROM MovimientoLote m
        WHERE m.empresaId = :empresaId
        AND m.fechaMovimiento BETWEEN :fechaInicio AND :fechaFin
        ORDER BY m.fechaMovimiento DESC
    """)
    Page<MovimientoLote> findMovimientosPorRangoFechas(
        @Param("empresaId") Long empresaId,
        @Param("fechaInicio") LocalDateTime fechaInicio,
        @Param("fechaFin") LocalDateTime fechaFin,
        Pageable pageable
    );

    /**
     * Encontrar movimientos por documento
     */
    List<MovimientoLote> findByDocumentoTipoAndDocumentoNumeroAndEmpresaId(
        String documentoTipo,
        String documentoNumero,
        Long empresaId
    );

    /**
     * Últimos N movimientos de un lote
     */
    @Query("""
        SELECT m FROM MovimientoLote m
        WHERE m.loteId = :loteId
        AND m.empresaId = :empresaId
        ORDER BY m.fechaMovimiento DESC
        LIMIT :limite
    """)
    List<MovimientoLote> findUltimosMovimientos(
        @Param("loteId") Long loteId,
        @Param("empresaId") Long empresaId,
        @Param("limite") int limite
    );
}
