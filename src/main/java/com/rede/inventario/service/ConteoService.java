package com.rede.inventario.service;

import com.rede.inventario.entity.*;
import com.rede.inventario.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConteoService {

    private final ConteoRepository conteoRepository;
    private final ConteoDetalleRepository conteoDetalleRepository;
    private final ConteoAjusteRepository conteoAjusteRepository;
    private final StockRepository stockRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoInventarioRepository movimientoInventarioRepository;

    // ========== LISTADOS ==========

    public List<Conteo> listarPorEmpresa(Long empresaId) {
        return conteoRepository.findByEmpresaId(empresaId);
    }

    public List<Conteo> listarPorEmpresaYEstado(Long empresaId, Conteo.EstadoConteo estado) {
        return conteoRepository.findByEmpresaIdAndEstado(empresaId, estado);
    }

    public List<Conteo> listarPorEmpresaYAlmacen(Long empresaId, Long almacenId) {
        return conteoRepository.findByEmpresaIdAndAlmacenId(empresaId, almacenId);
    }

    public Conteo obtenerPorId(Long idConteo) {
        return conteoRepository.findById(idConteo)
                .orElseThrow(() -> new RuntimeException("Conteo no encontrado: " + idConteo));
    }

    // ========== CREACIÓN Y PLANIFICACIÓN ==========

    @Transactional
    public Conteo crearConteo(Conteo conteo) {
        log.info("Creando nuevo conteo tipo {} para almacén {}", conteo.getTipoConteo(), conteo.getAlmacenId());
        
        // Validaciones
        if (conteo.getFechaPlanificada() == null) {
            conteo.setFechaPlanificada(LocalDateTime.now());
        }
        
        conteo.setEstado(Conteo.EstadoConteo.PLANIFICADO);
        
        return conteoRepository.save(conteo);
    }

    // ========== INICIAR CONTEO ==========

    @Transactional
    public Conteo iniciarConteo(Long idConteo, Long usuarioId) {
        log.info("Iniciando conteo ID: {}", idConteo);
        
        Conteo conteo = obtenerPorId(idConteo);
        
        // Validar estado
        if (conteo.getEstado() != Conteo.EstadoConteo.PLANIFICADO) {
            throw new RuntimeException("Solo se pueden iniciar conteos en estado PLANIFICADO");
        }
        
        // Cambiar estado
        conteo.setEstado(Conteo.EstadoConteo.EN_PROCESO);
        conteo.setFechaInicio(LocalDateTime.now());
        conteoRepository.save(conteo);
        
        // Generar detalles según tipo de conteo
        generarDetallesConteo(conteo, usuarioId);
        
        return conteo;
    }

    private void generarDetallesConteo(Conteo conteo, Long usuarioId) {
        List<Stock> stockList;
        
        switch (conteo.getTipoConteo()) {
            case TOTAL:
                // Traer todos los productos del almacén
                stockList = stockRepository.findByAlmacenId(conteo.getAlmacenId());
                break;
                
            case CICLICO:
                // Traer productos según categoría especificada en observaciones
                // Por ahora traemos todos, en el futuro se puede filtrar por categoría
                stockList = stockRepository.findByAlmacenId(conteo.getAlmacenId());
                break;
                
            case SELECTIVO:
                // Para selectivo, no generamos detalles automáticamente
                // El usuario agregará los productos manualmente
                return;
                
            default:
                throw new RuntimeException("Tipo de conteo no soportado: " + conteo.getTipoConteo());
        }
        
        log.info("Generando {} detalles para conteo ID: {}", stockList.size(), conteo.getId());
        
        for (Stock stock : stockList) {
            ConteoDetalle detalle = ConteoDetalle.builder()
                    .conteoId(conteo.getId())
                    .productoId(stock.getProductoId())
                    .cantidadSistema(stock.getCantidadFisica())
                    .cantidadContada(BigDecimal.ZERO)
                    .diferencia(BigDecimal.ZERO)
                    .estado(ConteoDetalle.EstadoDetalle.PENDIENTE)
                    .usuarioConteoId(usuarioId)
                    .build();
            
            conteoDetalleRepository.save(detalle);
        }
    }

    // ========== REGISTRAR CONTEO ==========

    @Transactional
    public ConteoDetalle registrarConteo(Long idDetalle, BigDecimal cantidadContada, Long usuarioId) {
        log.info("Registrando conteo para detalle ID: {} - Cantidad: {}", idDetalle, cantidadContada);
        
        ConteoDetalle detalle = conteoDetalleRepository.findById(idDetalle)
                .orElseThrow(() -> new RuntimeException("Detalle de conteo no encontrado: " + idDetalle));
        
        // Validar que el conteo esté EN_PROCESO
        Conteo conteo = obtenerPorId(detalle.getConteoId());
        if (conteo.getEstado() != Conteo.EstadoConteo.EN_PROCESO) {
            throw new RuntimeException("El conteo no está en proceso");
        }
        
        // Registrar cantidad contada
        detalle.setCantidadContada(cantidadContada);
        detalle.calcularDiferencia(); // Calcula diferencia automáticamente
        detalle.setEstado(ConteoDetalle.EstadoDetalle.CONTADO);
        detalle.setFechaConteo(LocalDateTime.now());
        
        return conteoDetalleRepository.save(detalle);
    }

    @Transactional
    public ConteoDetalle agregarProductoSelectivo(Long idConteo, Long productoId, BigDecimal cantidadContada, Long usuarioId) {
        log.info("Agregando producto {} a conteo selectivo ID: {}", productoId, idConteo);
        
        Conteo conteo = obtenerPorId(idConteo);
        
        if (conteo.getTipoConteo() != Conteo.TipoConteo.SELECTIVO) {
            throw new RuntimeException("Solo se pueden agregar productos manualmente en conteos SELECTIVOS");
        }
        
        if (conteo.getEstado() != Conteo.EstadoConteo.EN_PROCESO) {
            throw new RuntimeException("El conteo no está en proceso");
        }
        
        // Obtener cantidad del sistema
        Stock stock = stockRepository.findByAlmacenIdAndProductoId(conteo.getAlmacenId(), productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado en almacén"));
        
        ConteoDetalle detalle = ConteoDetalle.builder()
                .conteoId(idConteo)
                .productoId(productoId)
                .cantidadSistema(stock.getCantidadFisica())
                .cantidadContada(cantidadContada)
                .estado(ConteoDetalle.EstadoDetalle.CONTADO)
                .fechaConteo(LocalDateTime.now())
                .usuarioConteoId(usuarioId)
                .build();
        
        detalle.calcularDiferencia();
        
        return conteoDetalleRepository.save(detalle);
    }

    // ========== FINALIZAR CONTEO ==========

    @Transactional
    public Conteo finalizarConteo(Long idConteo) {
        log.info("Finalizando conteo ID: {}", idConteo);
        
        Conteo conteo = obtenerPorId(idConteo);
        
        if (conteo.getEstado() != Conteo.EstadoConteo.EN_PROCESO) {
            throw new RuntimeException("Solo se pueden finalizar conteos EN_PROCESO");
        }
        
        // Validar que todos los productos estén contados (excepto SELECTIVO)
        if (conteo.getTipoConteo() != Conteo.TipoConteo.SELECTIVO) {
            Long pendientes = conteoDetalleRepository.countByConteoIdAndEstado(
                    idConteo, ConteoDetalle.EstadoDetalle.PENDIENTE);
            
            if (pendientes > 0) {
                throw new RuntimeException("Aún hay " + pendientes + " productos sin contar");
            }
        }
        
        conteo.setEstado(Conteo.EstadoConteo.FINALIZADO);
        conteo.setFechaFin(LocalDateTime.now());
        
        return conteoRepository.save(conteo);
    }

    // ========== APROBAR CONTEO ==========

    @Transactional
    public Conteo aprobarConteo(Long idConteo, Long usuarioAprobadorId) {
        log.info("Aprobando conteo ID: {}", idConteo);
        
        Conteo conteo = obtenerPorId(idConteo);
        
        if (conteo.getEstado() != Conteo.EstadoConteo.FINALIZADO) {
            throw new RuntimeException("Solo se pueden aprobar conteos FINALIZADOS");
        }
        
        // Obtener detalles con diferencias
        List<ConteoDetalle> detallesConDiferencias = conteoDetalleRepository.findByConteoIdWithDiferencias(idConteo);
        
        log.info("Generando {} ajustes automáticos", detallesConDiferencias.size());
        
        // Generar movimientos de ajuste para cada diferencia
        for (ConteoDetalle detalle : detallesConDiferencias) {
            generarAjusteAutomatico(conteo, detalle, usuarioAprobadorId);
        }
        
        // Cambiar estado a APROBADO
        conteo.setEstado(Conteo.EstadoConteo.APROBADO);
        conteo.setFechaAprobacion(LocalDateTime.now());
        conteo.setUsuarioAprobacionId(usuarioAprobadorId);
        
        // Aprobar todos los detalles
        detallesConDiferencias.forEach(detalle -> {
            detalle.setEstado(ConteoDetalle.EstadoDetalle.APROBADO);
            conteoDetalleRepository.save(detalle);
        });
        
        return conteoRepository.save(conteo);
    }

    private void generarAjusteAutomatico(Conteo conteo, ConteoDetalle detalle, Long usuarioId) {
        log.info("Generando ajuste para producto {} - Diferencia: {}", 
                detalle.getProductoId(), detalle.getDiferencia());
        
        // Determinar tipo de movimiento
        MovimientoInventario.TipoMovimiento tipoMovimiento = MovimientoInventario.TipoMovimiento.AJUSTE;
        
        // Crear movimiento de ajuste
        MovimientoInventario movimiento = MovimientoInventario.builder()
                .empresaId(conteo.getEmpresaId())
                .almacenOrigenId(conteo.getAlmacenId())
                .productoId(detalle.getProductoId())
                .tipoMovimiento(tipoMovimiento)
                .cantidad(detalle.getDiferencia().abs()) // Siempre positivo
                .costoUnitario(BigDecimal.ZERO) // Se puede mejorar obteniendo del kardex
                .fechaMovimiento(LocalDateTime.now())
                .observaciones("Ajuste automático por conteo ID: " + conteo.getId() + 
                              " - Diferencia detectada: " + detalle.getDiferencia())
                .usuarioId(usuarioId)
                .build();
        
        // Guardar movimiento
        MovimientoInventario movimientoGuardado = movimientoInventarioRepository.save(movimiento);
        
        // ========== ACTUALIZAR STOCK ==========
        Stock stock = stockRepository.findByAlmacenIdAndProductoId(
                conteo.getAlmacenId(), detalle.getProductoId())
                .orElseThrow(() -> new RuntimeException(
                        "No se encontró stock para producto " + detalle.getProductoId() + 
                        " en almacén " + conteo.getAlmacenId()));
        
        BigDecimal diferencia = detalle.getDiferencia();
        
        if (diferencia.compareTo(BigDecimal.ZERO) > 0) {
            // SOBRANTE: Aumentar stock
            log.info("Ajuste POSITIVO (+{}): Stock actual {} -> {}", 
                    diferencia, stock.getCantidadFisica(), stock.getCantidadFisica().add(diferencia));
            stock.setCantidadFisica(stock.getCantidadFisica().add(diferencia));
            stock.setCantidadDisponible(stock.getCantidadDisponible().add(diferencia));
        } else {
            // FALTANTE: Disminuir stock
            log.info("Ajuste NEGATIVO ({}): Stock actual {} -> {}", 
                    diferencia, stock.getCantidadFisica(), stock.getCantidadFisica().add(diferencia));
            stock.setCantidadFisica(stock.getCantidadFisica().add(diferencia)); // diferencia ya es negativa
            stock.setCantidadDisponible(stock.getCantidadDisponible().add(diferencia));
        }
        
        stock.setFechaUltimaActualizacion(LocalDateTime.now());
        stockRepository.save(stock);
        log.info("Stock actualizado: Cantidad física = {}, Disponible = {}", 
                stock.getCantidadFisica(), stock.getCantidadDisponible());
        
        // Registrar ajuste
        ConteoAjuste ajuste = ConteoAjuste.builder()
                .conteoId(conteo.getId())
                .movimientoId(movimientoGuardado.getIdMovimiento())
                .productoId(detalle.getProductoId())
                .cantidadAjuste(detalle.getDiferencia())
                .tipoAjuste(detalle.getDiferencia().compareTo(BigDecimal.ZERO) > 0 
                        ? ConteoAjuste.TipoAjuste.POSITIVO 
                        : ConteoAjuste.TipoAjuste.NEGATIVO)
                .observaciones("Ajuste generado por conteo físico")
                .usuarioCreacionId(usuarioId)
                .build();
        
        conteoAjusteRepository.save(ajuste);
        
        log.info("Ajuste generado exitosamente - Movimiento ID: {}", movimientoGuardado.getIdMovimiento());
    }

    // ========== RECHAZAR CONTEO ==========

    @Transactional
    public Conteo rechazarConteo(Long idConteo, String motivoRechazo, Long usuarioAprobadorId) {
        log.info("Rechazando conteo ID: {} - Motivo: {}", idConteo, motivoRechazo);
        
        Conteo conteo = obtenerPorId(idConteo);
        
        if (conteo.getEstado() != Conteo.EstadoConteo.FINALIZADO) {
            throw new RuntimeException("Solo se pueden rechazar conteos FINALIZADOS");
        }
        
        conteo.setEstado(Conteo.EstadoConteo.RECHAZADO);
        conteo.setFechaAprobacion(LocalDateTime.now());
        conteo.setUsuarioAprobacionId(usuarioAprobadorId);
        conteo.setObservaciones(conteo.getObservaciones() + "\n[RECHAZO] " + motivoRechazo);
        
        return conteoRepository.save(conteo);
    }

    // ========== CONSULTAS Y REPORTES ==========

    public List<ConteoDetalle> obtenerDetalles(Long idConteo) {
        List<ConteoDetalle> detalles = conteoDetalleRepository.findByConteoId(idConteo);
        
        // Enriquecer con datos del producto
        detalles.forEach(detalle -> {
            productoRepository.findById(detalle.getProductoId()).ifPresent(producto -> {
                detalle.setProductoNombre(producto.getNombre());
                detalle.setProductoSku(producto.getSku());
            });
        });
        
        return detalles;
    }

    public List<ConteoDetalle> obtenerDetallesConDiferencias(Long idConteo) {
        List<ConteoDetalle> detalles = conteoDetalleRepository.findByConteoIdWithDiferencias(idConteo);
        
        // Enriquecer con datos del producto
        detalles.forEach(detalle -> {
            productoRepository.findById(detalle.getProductoId()).ifPresent(producto -> {
                detalle.setProductoNombre(producto.getNombre());
                detalle.setProductoSku(producto.getSku());
            });
        });
        
        return detalles;
    }

    public List<ConteoAjuste> obtenerAjustes(Long idConteo) {
        return conteoAjusteRepository.findByConteoId(idConteo);
    }

    public Long contarPendientes(Long idConteo) {
        return conteoDetalleRepository.countByConteoIdAndEstado(
                idConteo, ConteoDetalle.EstadoDetalle.PENDIENTE);
    }
}
