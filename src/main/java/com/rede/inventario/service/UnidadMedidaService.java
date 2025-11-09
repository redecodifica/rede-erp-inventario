package com.rede.inventario.service;

import com.rede.inventario.dto.UnidadMedidaDTO;
import com.rede.inventario.entity.UnidadMedida;
import com.rede.inventario.repository.ProductoRepository;
import com.rede.inventario.repository.UnidadMedidaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de Unidades de Medida SUNAT
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UnidadMedidaService {

    private final UnidadMedidaRepository unidadMedidaRepository;
    private final ProductoRepository productoRepository;

    /**
     * Lista todas las unidades de medida activas de una empresa
     */
    @Transactional(readOnly = true)
    public List<UnidadMedidaDTO> listarUnidades(Long empresaId) {
        log.debug("Listando unidades de medida activas para empresa: {}", empresaId);
        return unidadMedidaRepository.findByEmpresaIdAndActivoTrueOrderByCodigoAsc(empresaId)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene una unidad de medida por su ID
     */
    @Transactional(readOnly = true)
    public UnidadMedidaDTO obtenerUnidad(Long id, Long empresaId) {
        log.debug("Obteniendo unidad de medida con ID: {} para empresa: {}", id, empresaId);
        UnidadMedida unidad = unidadMedidaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Unidad de medida no encontrada: " + id));
        
        if (!unidad.getEmpresaId().equals(empresaId)) {
            throw new RuntimeException("No tiene permisos para acceder a esta unidad");
        }
        
        return convertirADTO(unidad);
    }

    /**
     * Busca unidades de medida por nombre
     */
    @Transactional(readOnly = true)
    public List<UnidadMedidaDTO> buscarUnidades(String termino, Long empresaId) {
        log.debug("Buscando unidades de medida con término: {} para empresa: {}", termino, empresaId);
        return unidadMedidaRepository.findByEmpresaIdAndNombreContainingIgnoreCaseOrderByCodigoAsc(empresaId, termino)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Lista unidades de medida por tipo
     */
    @Transactional(readOnly = true)
    public List<UnidadMedidaDTO> listarPorTipo(String tipo, Long empresaId) {
        log.debug("Listando unidades de medida por tipo: {} para empresa: {}", tipo, empresaId);
        return unidadMedidaRepository.findByEmpresaIdAndTipoOrderByCodigoAsc(empresaId, tipo)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Convierte una entidad UnidadMedida a DTO
     */
    private UnidadMedidaDTO convertirADTO(UnidadMedida unidad) {
        // Contar productos que usan esta unidad de medida como unidad de venta
        Long cantidadProductos = productoRepository.countByUnidadVentaId(unidad.getId());

        return UnidadMedidaDTO.builder()
                .id(unidad.getId())
                .empresaId(unidad.getEmpresaId())
                .codigo(unidad.getCodigo())
                .codigoInterno(unidad.getCodigoInterno())
                .nombre(unidad.getNombre())
                .simbolo(unidad.getSimbolo())
                .tipo(unidad.getTipo())
                .activo(unidad.getActivo())
                .fechaCreacion(unidad.getFechaCreacion())
                .fechaActualizacion(unidad.getFechaActualizacion())
                .cantidadProductos(cantidadProductos)
                .build();
    }
}
