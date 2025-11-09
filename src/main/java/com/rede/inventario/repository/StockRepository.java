package com.rede.inventario.repository;

import com.rede.inventario.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    // Buscar stock de un producto en un almacén
    Optional<Stock> findByAlmacenIdAndProductoId(Long almacenId, Long productoId);

    // Buscar stock de un producto en un almacén (orden inverso para compatibilidad)
    List<Stock> findByProductoIdAndAlmacenId(Long productoId, Long almacenId);

    // Buscar todo el stock de un producto en todos los almacenes
    List<Stock> findByProductoId(Long productoId);

    // Stock por almacén
    List<Stock> findByAlmacenId(Long almacenId);

    // Stock por empresa
    List<Stock> findByEmpresaId(Long empresaId);

    // Productos con stock en un almacén
    @Query("SELECT s FROM Stock s WHERE s.almacenId = :almacenId " +
           "AND s.cantidadFisica > 0")
    List<Stock> findStockDisponibleEnAlmacen(@Param("almacenId") Long almacenId);

    // Actualizar cantidad reservada
    @Modifying
    @Query("UPDATE Stock s SET s.cantidadReservada = s.cantidadReservada + :cantidad " +
           "WHERE s.almacenId = :almacenId AND s.productoId = :productoId")
    int incrementarReserva(
            @Param("almacenId") Long almacenId,
            @Param("productoId") Long productoId,
            @Param("cantidad") BigDecimal cantidad);

    // Liberar reserva
    @Modifying
    @Query("UPDATE Stock s SET s.cantidadReservada = s.cantidadReservada - :cantidad " +
           "WHERE s.almacenId = :almacenId AND s.productoId = :productoId")
    int liberarReserva(
            @Param("almacenId") Long almacenId,
            @Param("productoId") Long productoId,
            @Param("cantidad") BigDecimal cantidad);
}
