package com.rede.inventario.repository;

import com.rede.inventario.entity.ConteoAjuste;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConteoAjusteRepository extends JpaRepository<ConteoAjuste, Long> {

    List<ConteoAjuste> findByConteoId(Long conteoId);

    List<ConteoAjuste> findByProductoId(Long productoId);

    List<ConteoAjuste> findByMovimientoId(Long movimientoId);

    @Query("SELECT ca FROM ConteoAjuste ca WHERE ca.conteoId = :conteoId AND ca.tipoAjuste = :tipoAjuste")
    List<ConteoAjuste> findByConteoIdAndTipoAjuste(
            @Param("conteoId") Long conteoId,
            @Param("tipoAjuste") ConteoAjuste.TipoAjuste tipoAjuste
    );

    @Query("SELECT COUNT(ca) FROM ConteoAjuste ca WHERE ca.conteoId = :conteoId")
    Long countByConteoId(@Param("conteoId") Long conteoId);
}
