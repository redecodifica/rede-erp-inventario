package com.rede.inventario.repository;

import com.rede.inventario.entity.CategoriaProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto, Long> {

    /**
     * Busca todas las categorías de una empresa
     */
    List<CategoriaProducto> findByEmpresaIdAndActivoOrderByNombreAsc(Long empresaId, Boolean activo);

    /**
     * Busca categorías activas de una empresa
     */
    List<CategoriaProducto> findByEmpresaIdAndActivoTrueOrderByNombreAsc(Long empresaId);

    /**
     * Busca categorías raíz (sin padre) de una empresa
     */
    List<CategoriaProducto> findByEmpresaIdAndCategoriaPadreIdIsNullAndActivoTrueOrderByNombreAsc(Long empresaId);

    /**
     * Busca categorías hijas de una categoría padre
     */
    List<CategoriaProducto> findByEmpresaIdAndCategoriaPadreIdAndActivoTrueOrderByNombreAsc(
            Long empresaId, Long categoriaPadreId);

    /**
     * Busca una categoría por código
     */
    Optional<CategoriaProducto> findByEmpresaIdAndCodigo(Long empresaId, String codigo);

    /**
     * Busca categorías por nombre (búsqueda parcial)
     */
    List<CategoriaProducto> findByEmpresaIdAndNombreContainingIgnoreCaseAndActivoTrue(Long empresaId, String nombre);

    /**
     * Verifica si existe una categoría con el mismo nombre
     */
    boolean existsByEmpresaIdAndNombreIgnoreCaseAndIdNot(Long empresaId, String nombre, Long id);

    /**
     * Verifica si existe una categoría con el mismo código
     */
    boolean existsByEmpresaIdAndCodigoIgnoreCaseAndIdNot(Long empresaId, String codigo, Long id);

    /**
     * Cuenta productos asociados a una categoría (usando tabla producto_categorias)
     */
    @Query("SELECT COUNT(pc) FROM ProductoCategoria pc WHERE pc.categoriaId = :categoriaId")
    long countProductosByCategoria(@Param("categoriaId") Long categoriaId);

    /**
     * Cuenta categorías hijas de una categoría
     */
    long countByCategoriaPadreIdAndActivoTrue(Long categoriaPadreId);
}
