package com.rede.inventario.service;

import com.rede.inventario.dto.MarcaDTO;
import com.rede.inventario.dto.MarcaRequest;
import com.rede.inventario.entity.Marca;
import com.rede.inventario.repository.MarcaRepository;
import com.rede.inventario.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service: Gestión de Marcas
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MarcaService {

    private final MarcaRepository marcaRepository;
    private final ProductoRepository productoRepository;

    /**
     * Obtener empresa_id del contexto (temporal hardcoded)
     */
    private Long getEmpresaIdFromToken() {
        return 1L; // Hardcoded para pruebas
    }

    /**
     * Listar todas las marcas activas de una empresa
     */
    @Transactional(readOnly = true)
    public List<MarcaDTO> listarMarcas(Long empresaId) {
        log.info("Listando marcas activas para empresa: {}", empresaId);
        List<Marca> marcas = marcaRepository.findByEmpresaIdAndActivoTrueOrderByNombreAsc(empresaId);
        return marcas.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Listar marcas con paginación
     */
    @Transactional(readOnly = true)
    public Page<MarcaDTO> listarMarcasPaginado(Long empresaId, Pageable pageable) {
        log.info("Listando marcas paginadas para empresa: {}", empresaId);
        return marcaRepository.findByEmpresaIdOrderByNombreAsc(empresaId, pageable)
                .map(this::convertirADTO);
    }

    /**
     * Obtener una marca por ID
     */
    @Transactional(readOnly = true)
    public MarcaDTO obtenerMarca(Long id, Long empresaId) {
        log.info("Obteniendo marca {} para empresa: {}", id, empresaId);
        Marca marca = marcaRepository.findById(id)
                .filter(m -> m.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));
        return convertirADTO(marca);
    }

    /**
     * Buscar marcas por nombre
     */
    @Transactional(readOnly = true)
    public List<MarcaDTO> buscarMarcas(Long empresaId, String termino) {
        log.info("Buscando marcas con término '{}' para empresa: {}", termino, empresaId);
        List<Marca> marcas = marcaRepository
                .findByEmpresaIdAndNombreContainingIgnoreCaseAndActivoTrue(empresaId, termino);
        return marcas.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Crear una nueva marca
     */
    @Transactional
    public MarcaDTO crearMarca(MarcaRequest request, Long empresaId) {
        log.info("Creando marca '{}' para empresa: {}", request.getNombre(), empresaId);

        // Validar código único
        if (marcaRepository.existsByEmpresaIdAndCodigoIgnoreCaseAndIdNot(empresaId, request.getCodigo(), 0L)) {
            throw new RuntimeException("Ya existe una marca con ese código");
        }

        // Validar nombre único
        if (marcaRepository.existsByEmpresaIdAndNombreIgnoreCaseAndIdNot(empresaId, request.getNombre(), 0L)) {
            throw new RuntimeException("Ya existe una marca con ese nombre");
        }

        Marca marca = Marca.builder()
                .empresaId(empresaId)
                .codigo(request.getCodigo().trim().toUpperCase())
                .nombre(request.getNombre().trim())
                .descripcion(request.getDescripcion())
                .paisOrigen(request.getPaisOrigen() != null ? request.getPaisOrigen().trim().toUpperCase() : null)
                .activo(request.getActivo() != null ? request.getActivo() : true)
                .build();

        marca = marcaRepository.save(marca);
        log.info("Marca creada exitosamente con ID: {}", marca.getId());
        return convertirADTO(marca);
    }

    /**
     * Actualizar una marca existente
     */
    @Transactional
    public MarcaDTO actualizarMarca(Long id, MarcaRequest request, Long empresaId) {
        log.info("Actualizando marca {} para empresa: {}", id, empresaId);

        Marca marca = marcaRepository.findById(id)
                .filter(m -> m.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));

        // Validar código único (excluyendo el actual)
        if (marcaRepository.existsByEmpresaIdAndCodigoIgnoreCaseAndIdNot(empresaId, request.getCodigo(), id)) {
            throw new RuntimeException("Ya existe una marca con ese código");
        }

        // Validar nombre único (excluyendo el actual)
        if (marcaRepository.existsByEmpresaIdAndNombreIgnoreCaseAndIdNot(empresaId, request.getNombre(), id)) {
            throw new RuntimeException("Ya existe una marca con ese nombre");
        }

        marca.setCodigo(request.getCodigo().trim().toUpperCase());
        marca.setNombre(request.getNombre().trim());
        marca.setDescripcion(request.getDescripcion());
        marca.setPaisOrigen(request.getPaisOrigen() != null ? request.getPaisOrigen().trim().toUpperCase() : null);
        marca.setActivo(request.getActivo() != null ? request.getActivo() : true);

        marca = marcaRepository.save(marca);
        log.info("Marca actualizada exitosamente");
        return convertirADTO(marca);
    }

    /**
     * Eliminar una marca (soft delete)
     */
    @Transactional
    public void eliminarMarca(Long id, Long empresaId) {
        log.info("Eliminando marca {} para empresa: {}", id, empresaId);

        Marca marca = marcaRepository.findById(id)
                .filter(m -> m.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));

        // Verificar si tiene productos asociados
        long cantidadProductos = productoRepository.countByMarcaId(id);
        if (cantidadProductos > 0) {
            throw new RuntimeException(
                    String.format("No se puede eliminar la marca. Tiene %d producto(s) asociado(s)", cantidadProductos)
            );
        }

        marca.setActivo(false);
        marcaRepository.save(marca);
        log.info("Marca eliminada exitosamente (soft delete)");
    }

    /**
     * Reactivar una marca
     */
    @Transactional
    public MarcaDTO reactivarMarca(Long id, Long empresaId) {
        log.info("Reactivando marca {} para empresa: {}", id, empresaId);

        Marca marca = marcaRepository.findById(id)
                .filter(m -> m.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));

        marca.setActivo(true);
        marca = marcaRepository.save(marca);
        log.info("Marca reactivada exitosamente");
        return convertirADTO(marca);
    }

    /**
     * Convertir Entity a DTO
     */
    private MarcaDTO convertirADTO(Marca marca) {
        // Contar productos con esta marca
        long cantidadProductos = productoRepository.countByMarcaId(marca.getId());

        return MarcaDTO.builder()
                .id(marca.getId())
                .empresaId(marca.getEmpresaId())
                .codigo(marca.getCodigo())
                .nombre(marca.getNombre())
                .descripcion(marca.getDescripcion())
                .paisOrigen(marca.getPaisOrigen())
                .activo(marca.getActivo())
                .fechaCreacion(marca.getFechaCreacion())
                .fechaActualizacion(marca.getFechaActualizacion())
                .cantidadProductos(cantidadProductos)
                .build();
    }
}
