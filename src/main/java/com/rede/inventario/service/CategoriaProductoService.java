package com.rede.inventario.service;

import com.rede.inventario.dto.CategoriaProductoDTO;
import com.rede.inventario.dto.CategoriaProductoRequest;
import com.rede.inventario.entity.CategoriaProducto;
import com.rede.inventario.repository.CategoriaProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoriaProductoService {

    private final CategoriaProductoRepository categoriaRepository;

    /**
     * Obtiene todas las categorías activas de una empresa
     */
    @Transactional(readOnly = true)
    public List<CategoriaProductoDTO> listarCategorias(Long empresaId) {
        log.info("Listando categorías activas para empresa: {}", empresaId);
        List<CategoriaProducto> categorias = categoriaRepository
                .findByEmpresaIdAndActivoTrueOrderByNombreAsc(empresaId);
        return categorias.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene categorías raíz (nivel superior)
     */
    @Transactional(readOnly = true)
    public List<CategoriaProductoDTO> listarCategoriasRaiz(Long empresaId) {
        log.info("Listando categorías raíz para empresa: {}", empresaId);
        List<CategoriaProducto> categorias = categoriaRepository
                .findByEmpresaIdAndCategoriaPadreIdIsNullAndActivoTrueOrderByNombreAsc(empresaId);
        return categorias.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene subcategorías de una categoría padre
     */
    @Transactional(readOnly = true)
    public List<CategoriaProductoDTO> listarSubcategorias(Long empresaId, Long categoriaPadreId) {
        log.info("Listando subcategorías de {} para empresa: {}", categoriaPadreId, empresaId);
        List<CategoriaProducto> categorias = categoriaRepository
                .findByEmpresaIdAndCategoriaPadreIdAndActivoTrueOrderByNombreAsc(empresaId, categoriaPadreId);
        return categorias.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene una categoría por ID
     */
    @Transactional(readOnly = true)
    public CategoriaProductoDTO obtenerCategoria(Long id, Long empresaId) {
        log.info("Obteniendo categoría {} para empresa: {}", id, empresaId);
        CategoriaProducto categoria = categoriaRepository.findById(id)
                .filter(c -> c.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
        return convertirADTO(categoria);
    }

    /**
     * Crea una nueva categoría
     */
    @Transactional
    public CategoriaProductoDTO crearCategoria(CategoriaProductoRequest request, Long empresaId) {
        log.info("Creando categoría '{}' para empresa: {}", request.getNombre(), empresaId);

        // Validar nombre único
        if (request.getNombre() != null) {
            boolean existe = categoriaRepository.existsByEmpresaIdAndNombreIgnoreCaseAndIdNot(
                    empresaId, request.getNombre(), 0L);
            if (existe) {
                throw new RuntimeException("Ya existe una categoría con ese nombre");
            }
        }

        // Validar código único si se proporciona
        if (request.getCodigo() != null && !request.getCodigo().isEmpty()) {
            boolean existe = categoriaRepository.existsByEmpresaIdAndCodigoIgnoreCaseAndIdNot(
                    empresaId, request.getCodigo(), 0L);
            if (existe) {
                throw new RuntimeException("Ya existe una categoría con ese código");
            }
        }

        CategoriaProducto categoria = new CategoriaProducto();
        categoria.setEmpresaId(empresaId);
        mapearDatosDesdeRequest(categoria, request);

        // Calcular nivel y ruta si tiene padre
        if (request.getCategoriaPadreId() != null) {
            CategoriaProducto padre = categoriaRepository.findById(request.getCategoriaPadreId())
                    .filter(c -> c.getEmpresaId().equals(empresaId))
                    .orElseThrow(() -> new RuntimeException("Categoría padre no encontrada"));
            categoria.setNivel(padre.getNivel() + 1);
        } else {
            categoria.setNivel(1);
        }

        categoria = categoriaRepository.save(categoria);

        // Actualizar ruta jerárquica después de guardar (necesita el ID)
        if (categoria.getCategoriaPadreId() != null) {
            CategoriaProducto padre = categoriaRepository.findById(categoria.getCategoriaPadreId()).get();
            categoria.setRuta(padre.getRuta() + categoria.getId() + "/");
        } else {
            categoria.setRuta("/" + categoria.getId() + "/");
        }
        categoria = categoriaRepository.save(categoria);

        log.info("Categoría creada exitosamente con ID: {}", categoria.getId());
        return convertirADTO(categoria);
    }

    /**
     * Actualiza una categoría existente
     */
    @Transactional
    public CategoriaProductoDTO actualizarCategoria(Long id, CategoriaProductoRequest request, Long empresaId) {
        log.info("Actualizando categoría {} para empresa: {}", id, empresaId);

        CategoriaProducto categoria = categoriaRepository.findById(id)
                .filter(c -> c.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        // Validar nombre único
        if (request.getNombre() != null) {
            boolean existe = categoriaRepository.existsByEmpresaIdAndNombreIgnoreCaseAndIdNot(
                    empresaId, request.getNombre(), id);
            if (existe) {
                throw new RuntimeException("Ya existe una categoría con ese nombre");
            }
        }

        // Validar código único
        if (request.getCodigo() != null && !request.getCodigo().isEmpty()) {
            boolean existe = categoriaRepository.existsByEmpresaIdAndCodigoIgnoreCaseAndIdNot(
                    empresaId, request.getCodigo(), id);
            if (existe) {
                throw new RuntimeException("Ya existe una categoría con ese código");
            }
        }

        // Validar que no se establezca como padre de sí misma
        if (request.getCategoriaPadreId() != null && request.getCategoriaPadreId().equals(id)) {
            throw new RuntimeException("Una categoría no puede ser su propia categoría padre");
        }

        mapearDatosDesdeRequest(categoria, request);
        categoria = categoriaRepository.save(categoria);

        log.info("Categoría actualizada exitosamente");
        return convertirADTO(categoria);
    }

    /**
     * Elimina (desactiva) una categoría
     */
    @Transactional
    public void eliminarCategoria(Long id, Long empresaId) {
        log.info("Eliminando categoría {} para empresa: {}", id, empresaId);

        CategoriaProducto categoria = categoriaRepository.findById(id)
                .filter(c -> c.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        // Verificar si tiene productos asociados
        long productosAsociados = categoriaRepository.countProductosByCategoria(id);
        if (productosAsociados > 0) {
            throw new RuntimeException("No se puede eliminar la categoría porque tiene " + 
                    productosAsociados + " productos asociados");
        }

        // Verificar si tiene subcategorías
        long subcategorias = categoriaRepository.countByCategoriaPadreIdAndActivoTrue(id);
        if (subcategorias > 0) {
            throw new RuntimeException("No se puede eliminar la categoría porque tiene " + 
                    subcategorias + " subcategorías");
        }

        categoria.setActivo(false);
        categoriaRepository.save(categoria);

        log.info("Categoría eliminada exitosamente");
    }

    /**
     * Busca categorías por nombre
     */
    @Transactional(readOnly = true)
    public List<CategoriaProductoDTO> buscarCategorias(Long empresaId, String termino) {
        log.info("Buscando categorías con término '{}' para empresa: {}", termino, empresaId);
        List<CategoriaProducto> categorias = categoriaRepository
                .findByEmpresaIdAndNombreContainingIgnoreCaseAndActivoTrue(empresaId, termino);
        return categorias.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private void mapearDatosDesdeRequest(CategoriaProducto categoria, CategoriaProductoRequest request) {
        categoria.setNombre(request.getNombre());
        categoria.setDescripcion(request.getDescripcion());
        categoria.setCategoriaPadreId(request.getCategoriaPadreId());
        categoria.setCodigo(request.getCodigo());
        categoria.setActivo(request.getActivo() != null ? request.getActivo() : true);
        // Campos no mapeados porque no existen en BD: ordenVisualizacion, permiteProductos, imagenUrl, color, icono
    }

    private CategoriaProductoDTO convertirADTO(CategoriaProducto categoria) {
        CategoriaProductoDTO dto = new CategoriaProductoDTO();
        dto.setId(categoria.getId());
        dto.setEmpresaId(categoria.getEmpresaId());
        dto.setNombre(categoria.getNombre());
        dto.setDescripcion(categoria.getDescripcion());
        dto.setCategoriaPadreId(categoria.getCategoriaPadreId());
        dto.setCodigo(categoria.getCodigo());
        dto.setActivo(categoria.getActivo());
        dto.setNivelJerarquia(categoria.getNivel()); // Mapear 'nivel' a 'nivelJerarquia'
        dto.setRutaJerarquia(categoria.getRuta()); // Mapear 'ruta' a 'rutaJerarquia'
        dto.setFechaCreacion(categoria.getFechaCreacion());
        dto.setFechaActualizacion(categoria.getFechaActualizacion());

        // Campos no existentes en BD - valores por defecto
        dto.setOrdenVisualizacion(0);
        dto.setPermiteProductos(true);
        dto.setImagenUrl(null);
        dto.setColor(null);
        dto.setIcono(null);

        // Obtener nombre de categoría padre si existe
        if (categoria.getCategoriaPadreId() != null) {
            categoriaRepository.findById(categoria.getCategoriaPadreId())
                    .ifPresent(padre -> dto.setCategoriaPadreNombre(padre.getNombre()));
        }

        // Contar productos y subcategorías
        dto.setCantidadProductos(categoriaRepository.countProductosByCategoria(categoria.getId()));
        dto.setCantidadSubcategorias(categoriaRepository.countByCategoriaPadreIdAndActivoTrue(categoria.getId()));

        return dto;
    }
}
