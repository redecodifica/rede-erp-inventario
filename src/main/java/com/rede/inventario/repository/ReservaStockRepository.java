package com.rede.inventario.repository;

import com.rede.inventario.entity.ReservaStock;
import com.rede.inventario.entity.ReservaStock.EstadoReserva;
import com.rede.inventario.entity.ReservaStock.TipoReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaStockRepository extends JpaRepository<ReservaStock, Long> {

    /**
     * Buscar reservas por empresa
     */
    List<ReservaStock> findByEmpresaId(Long empresaId);

    /**
     * Buscar reservas activas por empresa
     */
    List<ReservaStock> findByEmpresaIdAndEstado(Long empresaId, EstadoReserva estado);

    /**
     * Buscar reservas por producto
     */
    List<ReservaStock> findByProductoIdAndEstado(Long productoId, EstadoReserva estado);

    /**
     * Buscar reservas por almacén
     */
    List<ReservaStock> findByAlmacenIdAndEstado(Long almacenId, EstadoReserva estado);

    /**
     * Buscar reservas por stock específico
     */
    List<ReservaStock> findByStockIdAndEstado(Long stockId, EstadoReserva estado);

    /**
     * Buscar reservas por documento origen
     */
    List<ReservaStock> findByDocumentoOrigenTipoAndDocumentoOrigenId(
        String documentoOrigenTipo, 
        Long documentoOrigenId
    );

    /**
     * Buscar reservas vencidas (estado ACTIVO y fecha_vencimiento pasada)
     */
    @Query("SELECT r FROM ReservaStock r WHERE r.estado = 'ACTIVO' " +
           "AND r.fechaVencimiento IS NOT NULL " +
           "AND r.fechaVencimiento < :fecha")
    List<ReservaStock> findReservasVencidas(@Param("fecha") LocalDateTime fecha);

    /**
     * Buscar reservas por vencer (próximas 24 horas)
     */
    @Query("SELECT r FROM ReservaStock r WHERE r.estado = 'ACTIVO' " +
           "AND r.fechaVencimiento IS NOT NULL " +
           "AND r.fechaVencimiento BETWEEN :fechaInicio AND :fechaFin")
    List<ReservaStock> findReservasPorVencer(
        @Param("fechaInicio") LocalDateTime fechaInicio,
        @Param("fechaFin") LocalDateTime fechaFin
    );

    /**
     * Calcular total reservado de un producto en un almacén
     */
    @Query("SELECT COALESCE(SUM(r.cantidadReservada - r.cantidadLiberada), 0) " +
           "FROM ReservaStock r " +
           "WHERE r.productoId = :productoId " +
           "AND r.almacenId = :almacenId " +
           "AND r.estado = 'ACTIVO'")
    BigDecimal calcularTotalReservado(
        @Param("productoId") Long productoId,
        @Param("almacenId") Long almacenId
    );

    /**
     * Verificar stock disponible (físico - reservado)
     */
    @Query(value = "SELECT fn_obtener_stock_disponible(:p_stock_id)", nativeQuery = true)
    BigDecimal obtenerStockDisponible(@Param("p_stock_id") Long stockId);

    /**
     * Buscar reservas por tipo y estado
     */
    List<ReservaStock> findByTipoReservaAndEstado(TipoReserva tipoReserva, EstadoReserva estado);

    /**
     * Buscar reservas por empresa y producto
     */
    List<ReservaStock> findByEmpresaIdAndProductoIdAndEstado(
        Long empresaId, 
        Long productoId, 
        EstadoReserva estado
    );

    /**
     * Contar reservas activas por producto
     */
    Long countByProductoIdAndEstado(Long productoId, EstadoReserva estado);

    /**
     * Buscar reserva por ID y empresa (seguridad multi-tenant)
     */
    Optional<ReservaStock> findByIdAndEmpresaId(Long id, Long empresaId);
}
