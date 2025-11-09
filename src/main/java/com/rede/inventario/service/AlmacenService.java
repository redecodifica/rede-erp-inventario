package com.rede.inventario.service;

import com.rede.inventario.config.JwtAuthenticationFilter;
import com.rede.inventario.dto.AlmacenDTO;
import com.rede.inventario.dto.AlmacenRequest;
import com.rede.inventario.entity.Almacen;
import com.rede.inventario.repository.AlmacenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service: Gestión de Almacenes
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AlmacenService {

    private final AlmacenRepository almacenRepository;

    private Long getEmpresaIdFromToken() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof JwtAuthenticationFilter.JwtAuthenticationDetails) {
            return ((JwtAuthenticationFilter.JwtAuthenticationDetails) auth.getDetails()).getEmpresaId();
        }
        // DESARROLLO: Usar empresa_id=1 por defecto cuando no hay token JWT
        log.warn("No se encontró empresa_id en el token JWT, usando empresa_id=1 por defecto");
        return 1L;
    }

    @Transactional(readOnly = true)
    public List<AlmacenDTO> listarAlmacenes() {
        Long empresaId = getEmpresaIdFromToken();
        return almacenRepository.findByEmpresaIdAndActivoTrue(empresaId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AlmacenDTO> listarPorEstablecimiento(Long establecimientoId) {
        Long empresaId = getEmpresaIdFromToken();
        return almacenRepository.findByEmpresaIdAndEstablecimientoIdAndActivoTrue(empresaId, establecimientoId)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AlmacenDTO obtenerPorId(Long id) {
        Long empresaId = getEmpresaIdFromToken();
        Almacen almacen = almacenRepository.findById(id)
                .filter(a -> a.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Almacén no encontrado"));
        return convertirADTO(almacen);
    }

    @Transactional(readOnly = true)
    public AlmacenDTO obtenerAlmacenPrincipal() {
        Long empresaId = getEmpresaIdFromToken();
        Almacen almacen = almacenRepository.findByEmpresaIdAndEsPrincipalTrueAndActivoTrue(empresaId)
                .orElseThrow(() -> new RuntimeException("No hay almacén principal configurado"));
        return convertirADTO(almacen);
    }

    @Transactional
    public AlmacenDTO crearAlmacen(AlmacenRequest request) {
        Long empresaId = getEmpresaIdFromToken();

        if (almacenRepository.existsByEmpresaIdAndCodigo(empresaId, request.getCodigo())) {
            throw new RuntimeException("Ya existe un almacén con el código: " + request.getCodigo());
        }

        // Si se marca como principal, desmarcar otros
        if (Boolean.TRUE.equals(request.getEsPrincipal())) {
            almacenRepository.findByEmpresaIdAndEsPrincipalTrueAndActivoTrue(empresaId)
                    .ifPresent(actual -> {
                        actual.setEsPrincipal(false);
                        almacenRepository.save(actual);
                    });
        }

        Almacen almacen = Almacen.builder()
                .empresaId(empresaId)
                .establecimientoId(request.getEstablecimientoId())
                .codigo(request.getCodigo())
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .tipoAlmacen(request.getTipoAlmacen())
                .direccion(request.getDireccion())
                .responsableId(request.getResponsableId())
                .esPrincipal(request.getEsPrincipal())
                .activo(request.getActivo())
                .build();

        almacen = almacenRepository.save(almacen);
        log.info("Almacén creado: {} - {}", almacen.getCodigo(), almacen.getNombre());

        return convertirADTO(almacen);
    }

    @Transactional
    public AlmacenDTO actualizarAlmacen(Long id, AlmacenRequest request) {
        Long empresaId = getEmpresaIdFromToken();

        Almacen almacen = almacenRepository.findById(id)
                .filter(a -> a.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Almacén no encontrado"));

        if (!almacen.getCodigo().equals(request.getCodigo()) &&
            almacenRepository.existsByEmpresaIdAndCodigo(empresaId, request.getCodigo())) {
            throw new RuntimeException("Ya existe un almacén con el código: " + request.getCodigo());
        }

        // Si se marca como principal, desmarcar otros
        if (Boolean.TRUE.equals(request.getEsPrincipal()) && !almacen.getEsPrincipal()) {
            almacenRepository.findByEmpresaIdAndEsPrincipalTrueAndActivoTrue(empresaId)
                    .ifPresent(actual -> {
                        actual.setEsPrincipal(false);
                        almacenRepository.save(actual);
                    });
        }

        almacen.setEstablecimientoId(request.getEstablecimientoId());
        almacen.setCodigo(request.getCodigo());
        almacen.setNombre(request.getNombre());
        almacen.setDescripcion(request.getDescripcion());
        almacen.setTipoAlmacen(request.getTipoAlmacen());
        almacen.setDireccion(request.getDireccion());
        almacen.setResponsableId(request.getResponsableId());
        almacen.setEsPrincipal(request.getEsPrincipal());
        almacen.setActivo(request.getActivo());

        almacen = almacenRepository.save(almacen);
        log.info("Almacén actualizado: {} - {}", almacen.getCodigo(), almacen.getNombre());

        return convertirADTO(almacen);
    }

    @Transactional
    public void eliminarAlmacen(Long id) {
        Long empresaId = getEmpresaIdFromToken();

        Almacen almacen = almacenRepository.findById(id)
                .filter(a -> a.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Almacén no encontrado"));

        if (Boolean.TRUE.equals(almacen.getEsPrincipal())) {
            throw new RuntimeException("No se puede eliminar el almacén principal");
        }

        almacen.setActivo(false);
        almacenRepository.save(almacen);
        log.info("Almacén eliminado (soft): {} - {}", almacen.getCodigo(), almacen.getNombre());
    }

    private AlmacenDTO convertirADTO(Almacen almacen) {
        return AlmacenDTO.builder()
                .id(almacen.getId())
                .empresaId(almacen.getEmpresaId())
                .establecimientoId(almacen.getEstablecimientoId())
                .codigo(almacen.getCodigo())
                .nombre(almacen.getNombre())
                .descripcion(almacen.getDescripcion())
                .tipoAlmacen(almacen.getTipoAlmacen())
                .direccion(almacen.getDireccion())
                .responsableId(almacen.getResponsableId())
                .esPrincipal(almacen.getEsPrincipal())
                .activo(almacen.getActivo())
                .build();
    }
}
