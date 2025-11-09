package com.rede.inventario.repository;

import com.rede.inventario.entity.Marca;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MarcaRepository extends JpaRepository<Marca, Long> {

    /**
     * Busca todas las marcas de una empresa
     */
    List<Marca> findByEmpresaIdAndActivoOrderByNombreAsc(Long empresaId, Boolean activo);

    /**
     * Busca todas las marcas activas de una empresa
     */
    List<Marca> findByEmpresaIdAndActivoTrueOrderByNombreAsc(Long empresaId);

    /**
     * Busca marcas de una empresa con paginación
     */
    Page<Marca> findByEmpresaIdOrderByNombreAsc(Long empresaId, Pageable pageable);

    /**
     * Busca una marca por código
     */
    Optional<Marca> findByEmpresaIdAndCodigo(Long empresaId, String codigo);

    /**
     * Busca marcas por nombre (búsqueda parcial)
     */
    List<Marca> findByEmpresaIdAndNombreContainingIgnoreCaseAndActivoTrue(Long empresaId, String nombre);

    /**
     * Verifica si existe una marca con el mismo código
     */
    boolean existsByEmpresaIdAndCodigoIgnoreCaseAndIdNot(Long empresaId, String codigo, Long id);

    /**
     * Verifica si existe una marca con el mismo nombre
     */
    boolean existsByEmpresaIdAndNombreIgnoreCaseAndIdNot(Long empresaId, String nombre, Long id);
}
