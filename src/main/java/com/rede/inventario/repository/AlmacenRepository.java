package com.rede.inventario.repository;

import com.rede.inventario.entity.Almacen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlmacenRepository extends JpaRepository<Almacen, Long> {

    // Buscar por empresa
    List<Almacen> findByEmpresaIdAndActivoTrue(Long empresaId);

    // Buscar por establecimiento
    List<Almacen> findByEmpresaIdAndEstablecimientoIdAndActivoTrue(
            Long empresaId, Long establecimientoId);

    // Buscar almacén principal de una empresa
    Optional<Almacen> findByEmpresaIdAndEsPrincipalTrueAndActivoTrue(Long empresaId);

    // Buscar por código único
    Optional<Almacen> findByEmpresaIdAndCodigo(Long empresaId, String codigo);

    // Verificar si existe código
    boolean existsByEmpresaIdAndCodigo(Long empresaId, String codigo);
}
