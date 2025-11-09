package com.rede.inventario.repository;

import com.rede.inventario.entity.UnidadMedida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para Unidades de Medida SUNAT
 */
@Repository
public interface UnidadMedidaRepository extends JpaRepository<UnidadMedida, Long> {

    /**
     * Lista todas las unidades de una empresa ordenadas por código
     */
    List<UnidadMedida> findByEmpresaIdOrderByCodigoAsc(Long empresaId);

    /**
     * Lista unidades activas de una empresa
     */
    List<UnidadMedida> findByEmpresaIdAndActivoTrueOrderByCodigoAsc(Long empresaId);

    /**
     * Busca unidades por nombre (búsqueda parcial, case-insensitive)
     */
    List<UnidadMedida> findByEmpresaIdAndNombreContainingIgnoreCaseOrderByCodigoAsc(Long empresaId, String termino);

    /**
     * Busca unidades por tipo
     */
    List<UnidadMedida> findByEmpresaIdAndTipoOrderByCodigoAsc(Long empresaId, String tipo);

    /**
     * Busca una unidad por código SUNAT
     */
    Optional<UnidadMedida> findByEmpresaIdAndCodigo(Long empresaId, String codigo);
}
