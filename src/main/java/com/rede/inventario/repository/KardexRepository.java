package com.rede.inventario.repository;

import com.rede.inventario.entity.Kardex;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface KardexRepository extends JpaRepository<Kardex, Long> {

    // Kardex por producto
    Page<Kardex> findByProductoIdOrderByFechaMovimientoDesc(
            Long productoId, Pageable pageable);

    // Kardex por producto y almacén
    Page<Kardex> findByProductoIdAndAlmacenIdOrderByFechaMovimientoDesc(
            Long productoId, Long almacenId, Pageable pageable);

    // Kardex por rango de fechas
    @Query("SELECT k FROM Kardex k WHERE k.empresaId = :empresaId " +
           "AND k.fechaMovimiento BETWEEN :fechaInicio AND :fechaFin " +
           "ORDER BY k.fechaMovimiento DESC")
    List<Kardex> findByEmpresaAndFechaRange(
            @Param("empresaId") Long empresaId,
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin);

    // Último movimiento de un producto en un almacén
    @Query("SELECT k FROM Kardex k WHERE k.productoId = :productoId " +
           "AND k.almacenId = :almacenId " +
           "ORDER BY k.fechaMovimiento DESC LIMIT 1")
    Kardex findUltimoMovimiento(
            @Param("productoId") Long productoId,
            @Param("almacenId") Long almacenId);
}
