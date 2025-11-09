package com.rede.inventario.repository;

import com.rede.inventario.entity.ConteoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ConteoDetalleRepository extends JpaRepository<ConteoDetalle, Long> {

    List<ConteoDetalle> findByConteoId(Long conteoId);

    List<ConteoDetalle> findByConteoIdAndEstado(Long conteoId, ConteoDetalle.EstadoDetalle estado);

    @Query("SELECT cd FROM ConteoDetalle cd WHERE cd.conteoId = :conteoId AND cd.diferencia <> 0")
    List<ConteoDetalle> findByConteoIdWithDiferencias(@Param("conteoId") Long conteoId);

    @Query("SELECT cd FROM ConteoDetalle cd WHERE cd.conteoId = :conteoId " +
           "AND (cd.diferencia > :limite OR cd.diferencia < -:limite)")
    List<ConteoDetalle> findByConteoIdWithDiferenciasSignificativas(
            @Param("conteoId") Long conteoId,
            @Param("limite") BigDecimal limite
    );

    @Query("SELECT COUNT(cd) FROM ConteoDetalle cd WHERE cd.conteoId = :conteoId AND cd.estado = :estado")
    Long countByConteoIdAndEstado(@Param("conteoId") Long conteoId, @Param("estado") ConteoDetalle.EstadoDetalle estado);

    @Query("SELECT SUM(ABS(cd.diferencia)) FROM ConteoDetalle cd WHERE cd.conteoId = :conteoId")
    BigDecimal sumDiferenciasByConteoId(@Param("conteoId") Long conteoId);
}
