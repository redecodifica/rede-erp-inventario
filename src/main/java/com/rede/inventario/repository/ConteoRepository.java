package com.rede.inventario.repository;

import com.rede.inventario.entity.Conteo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ConteoRepository extends JpaRepository<Conteo, Long> {

    List<Conteo> findByEmpresaId(Long empresaId);

    List<Conteo> findByEmpresaIdAndEstado(Long empresaId, Conteo.EstadoConteo estado);

    List<Conteo> findByEmpresaIdAndAlmacenId(Long empresaId, Long almacenId);

    List<Conteo> findByEmpresaIdAndTipoConteo(Long empresaId, Conteo.TipoConteo tipoConteo);

    @Query("SELECT c FROM Conteo c WHERE c.empresaId = :empresaId " +
           "AND c.fechaPlanificada BETWEEN :fechaInicio AND :fechaFin " +
           "ORDER BY c.fechaPlanificada DESC")
    List<Conteo> findByEmpresaIdAndFechaPlanificadaBetween(
            @Param("empresaId") Long empresaId,
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin
    );

    @Query("SELECT c FROM Conteo c WHERE c.empresaId = :empresaId " +
           "AND c.estado IN :estados ORDER BY c.fechaPlanificada DESC")
    List<Conteo> findByEmpresaIdAndEstadoIn(
            @Param("empresaId") Long empresaId,
            @Param("estados") List<Conteo.EstadoConteo> estados
    );

    @Query("SELECT COUNT(c) FROM Conteo c WHERE c.empresaId = :empresaId AND c.estado = :estado")
    Long countByEmpresaIdAndEstado(@Param("empresaId") Long empresaId, @Param("estado") Conteo.EstadoConteo estado);
}
