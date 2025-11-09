package com.rede.inventario.service;

import com.rede.inventario.dto.ProductoCategoriaDTO;
import com.rede.inventario.entity.CategoriaProducto;
import com.rede.inventario.entity.ProductoCategoria;
import com.rede.inventario.repository.CategoriaProductoRepository;
import com.rede.inventario.repository.ProductoCategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductoCategoriaService {

    private final ProductoCategoriaRepository productoCategoriaRepository;
    private final CategoriaProductoRepository categoriaProductoRepository;

    /**
     * Obtiene todas las categorías de un producto
     */
    @Transactional(readOnly = true)
    public List<ProductoCategoriaDTO> obtenerCategoriasPorProducto(Long productoId) {
        List<ProductoCategoria> relaciones = productoCategoriaRepository.findByProductoIdOrderByOrdenAsc(productoId);
        return relaciones.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Asigna una categoría a un producto
     */
    public ProductoCategoriaDTO asignarCategoria(Long productoId, Long categoriaId, Boolean esPrincipal) {
        // Verificar si ya existe la relación
        if (productoCategoriaRepository.existsByProductoIdAndCategoriaId(productoId, categoriaId)) {
            throw new RuntimeException("El producto ya tiene asignada esta categoría");
        }

        // Si se marca como principal, quitar el flag de principal de las demás
        if (Boolean.TRUE.equals(esPrincipal)) {
            productoCategoriaRepository.removePrincipalFlag(productoId);
        }

        // Crear la relación
        ProductoCategoria productoCategoria = new ProductoCategoria();
        productoCategoria.setProductoId(productoId);
        productoCategoria.setCategoriaId(categoriaId);
        productoCategoria.setEsPrincipal(esPrincipal != null ? esPrincipal : false);
        productoCategoria.setFechaAsignacion(LocalDateTime.now());
        productoCategoria.setOrden(0);

        ProductoCategoria saved = productoCategoriaRepository.save(productoCategoria);
        return convertirADTO(saved);
    }

    /**
     * Asigna múltiples categorías a un producto
     */
    public List<ProductoCategoriaDTO> asignarCategorias(Long productoId, List<Long> categoriasIds) {
        // Eliminar categorías existentes
        productoCategoriaRepository.deleteByProductoId(productoId);

        // Asignar las nuevas categorías (la primera será principal)
        List<ProductoCategoria> relaciones = categoriasIds.stream()
                .map(categoriaId -> {
                    ProductoCategoria pc = new ProductoCategoria();
                    pc.setProductoId(productoId);
                    pc.setCategoriaId(categoriaId);
                    pc.setEsPrincipal(categoriasIds.indexOf(categoriaId) == 0); // Primera es principal
                    pc.setFechaAsignacion(LocalDateTime.now());
                    pc.setOrden(categoriasIds.indexOf(categoriaId));
                    return pc;
                })
                .collect(Collectors.toList());

        List<ProductoCategoria> saved = productoCategoriaRepository.saveAll(relaciones);
        return saved.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Marca una categoría como principal
     */
    public ProductoCategoriaDTO marcarComoPrincipal(Long productoId, Long categoriaId) {
        // Quitar flag de principal de todas
        productoCategoriaRepository.removePrincipalFlag(productoId);

        // Buscar la relación y marcarla como principal
        ProductoCategoria relacion = productoCategoriaRepository
                .findByProductoIdAndCategoriaId(productoId, categoriaId)
                .orElseThrow(() -> new RuntimeException("No existe esta relación producto-categoría"));

        relacion.setEsPrincipal(true);
        ProductoCategoria saved = productoCategoriaRepository.save(relacion);
        return convertirADTO(saved);
    }

    /**
     * Elimina una categoría de un producto
     */
    public void eliminarCategoria(Long productoId, Long categoriaId) {
        productoCategoriaRepository.deleteByProductoIdAndCategoriaId(productoId, categoriaId);
    }

    /**
     * Elimina todas las categorías de un producto
     */
    public void eliminarTodasLasCategorias(Long productoId) {
        productoCategoriaRepository.deleteByProductoId(productoId);
    }

    /**
     * Convierte una entidad a DTO
     */
    private ProductoCategoriaDTO convertirADTO(ProductoCategoria pc) {
        ProductoCategoriaDTO dto = new ProductoCategoriaDTO();
        dto.setId(pc.getId());
        dto.setProductoId(pc.getProductoId());
        dto.setCategoriaId(pc.getCategoriaId());
        dto.setEsPrincipal(pc.getEsPrincipal());
        dto.setOrden(pc.getOrden());
        dto.setFechaAsignacion(pc.getFechaAsignacion());

        // Cargar información de la categoría
        categoriaProductoRepository.findById(pc.getCategoriaId()).ifPresent(categoria -> {
            dto.setCategoriaNombre(categoria.getNombre());
            dto.setCategoriaCodigo(categoria.getCodigo());
        });

        return dto;
    }
}
