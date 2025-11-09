package com.rede.inventario.service;

import com.rede.inventario.dto.CrearMovimientoRequest;
import com.rede.inventario.dto.MovimientoInventarioDTO;
import com.rede.inventario.entity.MovimientoInventario;
import com.rede.inventario.entity.MovimientoInventario.TipoMovimiento;
import com.rede.inventario.entity.Producto;
import com.rede.inventario.entity.Stock;
import com.rede.inventario.repository.MovimientoInventarioRepository;
import com.rede.inventario.repository.ProductoRepository;
import com.rede.inventario.repository.StockRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servicio de Movimientos de Inventario
 * Gestiona los movimientos de stock con actualización transaccional
 * 
 * @author Rede ERP
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MovimientoInventarioService {
    
    private final MovimientoInventarioRepository movimientoRepository;
    private final StockRepository stockRepository;
    private final ProductoRepository productoRepository;
    private final KardexService kardexService;
    
    // Empresa por defecto (multi-tenant)
    private static final Long EMPRESA_DEFAULT = 1L;
    
    /**
     * Registrar un nuevo movimiento de inventario
     * Actualiza el stock según el tipo de movimiento
     */
    public MovimientoInventarioDTO registrarMovimiento(CrearMovimientoRequest request) {
        log.info("Registrando movimiento {} para producto {} en almacén {}", 
                request.getTipoMovimiento(), request.getProductoId(), request.getAlmacenOrigenId());
        
        // Validaciones
        validarMovimiento(request);
        
        // Obtener producto
        Producto producto = productoRepository.findById(request.getProductoId())
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + request.getProductoId()));
        
        // Obtener o crear stock
        Stock stock = obtenerOCrearStock(request.getAlmacenOrigenId(), request.getProductoId());
        BigDecimal stockAnterior = stock.getCantidadFisica();
        
        // Procesar movimiento según tipo
        BigDecimal stockNuevo;
        switch (request.getTipoMovimiento()) {
            case INGRESO:
                stockNuevo = procesarIngreso(stock, request);
                break;
            case SALIDA:
                stockNuevo = procesarSalida(stock, request);
                break;
            case TRANSFERENCIA:
                stockNuevo = procesarTransferencia(stock, request);
                break;
            case AJUSTE:
                stockNuevo = procesarAjuste(stock, request);
                break;
            default:
                throw new IllegalArgumentException("Tipo de movimiento no soportado: " + request.getTipoMovimiento());
        }
        
        // Crear registro de movimiento
        MovimientoInventario movimiento = MovimientoInventario.builder()
                .empresaId(EMPRESA_DEFAULT)
                .tipoMovimiento(request.getTipoMovimiento())
                .almacenOrigenId(request.getAlmacenOrigenId())
                .almacenDestinoId(request.getAlmacenDestinoId())
                .productoId(request.getProductoId())
                .cantidad(request.getCantidad())
                .costoUnitario(request.getCostoUnitario() != null ? request.getCostoUnitario() : stock.getCostoUnitario())
                .costoTotal(request.getCostoUnitario() != null ? 
                        request.getCostoUnitario().multiply(request.getCantidad()) : 
                        stock.getCostoUnitario().multiply(request.getCantidad()))
                .stockAnterior(stockAnterior)
                .stockActual(stockNuevo)
                .motivo(request.getMotivo())
                .documentoReferencia(request.getDocumentoReferencia())
                .tipoDocumentoReferencia(request.getTipoDocumentoReferencia())
                .loteId(request.getLoteId())
                .serieId(request.getSerieId())
                .usuarioId(request.getUsuarioId())
                .fechaMovimiento(request.getFechaMovimiento() != null ? request.getFechaMovimiento() : LocalDateTime.now())
                .observaciones(request.getObservaciones())
                .anulado(false)
                .build();
        
        movimiento = movimientoRepository.save(movimiento);
        
        // Registrar en Kardex
        kardexService.registrarMovimiento(movimiento);
        
        // Actualizar costo promedio del producto si es un ingreso
        if (request.getTipoMovimiento() == TipoMovimiento.INGRESO && request.getCostoUnitario() != null) {
            actualizarCostoPromedio(producto, stock);
        }
        
        log.info("Movimiento registrado exitosamente. ID: {}, Stock anterior: {}, Stock nuevo: {}", 
                movimiento.getIdMovimiento(), stockAnterior, stockNuevo);
        
        return convertirADTO(movimiento, producto);
    }
    
    /**
     * Buscar movimientos con filtros
     */
    @Transactional(readOnly = true)
    public Page<MovimientoInventarioDTO> buscarMovimientos(
            Long productoId,
            Long almacenId,
            TipoMovimiento tipoMovimiento,
            Boolean anulado,
            LocalDateTime fechaDesde,
            LocalDateTime fechaHasta,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        
        Page<MovimientoInventario> movimientos = movimientoRepository.buscarMovimientos(
                EMPRESA_DEFAULT,
                productoId,
                almacenId,
                tipoMovimiento,
                anulado,
                fechaDesde,
                fechaHasta,
                pageable
        );
        
        return movimientos.map(this::convertirADTO);
    }
    
    /**
     * Obtener movimiento por ID
     */
    @Transactional(readOnly = true)
    public MovimientoInventarioDTO obtenerPorId(Long id) {
        MovimientoInventario movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Movimiento no encontrado: " + id));
        
        return convertirADTO(movimiento);
    }
    
    /**
     * Obtener Kardex de un producto
     */
    @Transactional(readOnly = true)
    public List<MovimientoInventarioDTO> obtenerKardex(
            Long productoId,
            Long almacenId,
            LocalDateTime fechaDesde,
            LocalDateTime fechaHasta
    ) {
        List<MovimientoInventario> movimientos = movimientoRepository.obtenerKardexProducto(
                EMPRESA_DEFAULT,
                productoId,
                almacenId,
                fechaDesde,
                fechaHasta
        );
        
        return movimientos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Anular un movimiento
     */
    public MovimientoInventarioDTO anularMovimiento(Long id, Long usuarioId, String motivo) {
        log.info("Anulando movimiento {}", id);
        
        MovimientoInventario movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Movimiento no encontrado: " + id));
        
        if (movimiento.getAnulado()) {
            throw new IllegalStateException("El movimiento ya está anulado");
        }
        
        // Revertir el stock
        Stock stock = stockRepository.findByAlmacenIdAndProductoId(
                movimiento.getAlmacenOrigenId(), 
                movimiento.getProductoId()
        ).orElseThrow(() -> new EntityNotFoundException("Stock no encontrado"));
        
        switch (movimiento.getTipoMovimiento()) {
            case INGRESO:
                // Restar la cantidad que se había sumado
                stock.setCantidadFisica(stock.getCantidadFisica().subtract(movimiento.getCantidad()));
                break;
            case SALIDA:
                // Sumar la cantidad que se había restado
                stock.setCantidadFisica(stock.getCantidadFisica().add(movimiento.getCantidad()));
                break;
            case TRANSFERENCIA:
                // Sumar en origen
                stock.setCantidadFisica(stock.getCantidadFisica().add(movimiento.getCantidad()));
                // Restar en destino
                if (movimiento.getAlmacenDestinoId() != null) {
                    Stock stockDestino = stockRepository.findByAlmacenIdAndProductoId(
                            movimiento.getAlmacenDestinoId(), 
                            movimiento.getProductoId()
                    ).orElseThrow(() -> new EntityNotFoundException("Stock destino no encontrado"));
                    stockDestino.setCantidadFisica(stockDestino.getCantidadFisica().subtract(movimiento.getCantidad()));
                    stockRepository.save(stockDestino);
                }
                break;
            case AJUSTE:
                // Revertir ajuste (depende de si fue positivo o negativo)
                BigDecimal diferencia = movimiento.getStockActual().subtract(movimiento.getStockAnterior());
                stock.setCantidadFisica(stock.getCantidadFisica().subtract(diferencia));
                break;
        }
        
        stockRepository.save(stock);
        
        // Marcar como anulado
        movimiento.setAnulado(true);
        movimiento.setFechaAnulacion(LocalDateTime.now());
        movimiento.setMotivoAnulacion(motivo);
        movimiento.setUsuarioAnulacionId(usuarioId);
        
        movimiento = movimientoRepository.save(movimiento);
        
        log.info("Movimiento {} anulado exitosamente", id);
        
        return convertirADTO(movimiento);
    }
    
    // ========== MÉTODOS PRIVADOS ==========
    
    /**
     * Validar datos del movimiento
     */
    private void validarMovimiento(CrearMovimientoRequest request) {
        if (request.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0");
        }
        
        if (request.getTipoMovimiento() == TipoMovimiento.TRANSFERENCIA) {
            if (request.getAlmacenDestinoId() == null) {
                throw new IllegalArgumentException("El almacén destino es obligatorio para transferencias");
            }
            if (request.getAlmacenOrigenId().equals(request.getAlmacenDestinoId())) {
                throw new IllegalArgumentException("El almacén origen y destino no pueden ser el mismo");
            }
        }
    }
    
    /**
     * Obtener o crear registro de stock
     */
    private Stock obtenerOCrearStock(Long almacenId, Long productoId) {
        return stockRepository.findByAlmacenIdAndProductoId(almacenId, productoId)
                .orElseGet(() -> {
                    log.info("Creando nuevo registro de stock para producto {} en almacén {}", productoId, almacenId);
                    Stock nuevoStock = Stock.builder()
                            .almacenId(almacenId)
                            .productoId(productoId)
                            .cantidadFisica(BigDecimal.ZERO)
                            .cantidadReservada(BigDecimal.ZERO)
                            .costoUnitario(BigDecimal.ZERO)
                            .empresaId(EMPRESA_DEFAULT)
                            .build();
                    return stockRepository.save(nuevoStock);
                });
    }
    
    /**
     * Procesar ingreso de mercancía
     */
    private BigDecimal procesarIngreso(Stock stock, CrearMovimientoRequest request) {
        BigDecimal nuevoStock = stock.getCantidadFisica().add(request.getCantidad());
        stock.setCantidadFisica(nuevoStock);
        
        // Actualizar costo unitario si se proporciona
        if (request.getCostoUnitario() != null) {
            stock.setCostoUnitario(request.getCostoUnitario());
        }
        
        stockRepository.save(stock);
        return nuevoStock;
    }
    
    /**
     * Procesar salida de mercancía
     */
    private BigDecimal procesarSalida(Stock stock, CrearMovimientoRequest request) {
        if (stock.getCantidadFisica().compareTo(request.getCantidad()) < 0) {
            throw new IllegalStateException(
                    String.format("Stock insuficiente. Disponible: %s, Solicitado: %s", 
                            stock.getCantidadFisica(), request.getCantidad())
            );
        }
        
        BigDecimal nuevoStock = stock.getCantidadFisica().subtract(request.getCantidad());
        stock.setCantidadFisica(nuevoStock);
        stockRepository.save(stock);
        return nuevoStock;
    }
    
    /**
     * Procesar transferencia entre almacenes
     */
    private BigDecimal procesarTransferencia(Stock stockOrigen, CrearMovimientoRequest request) {
        // Validar stock origen suficiente
        if (stockOrigen.getCantidadFisica().compareTo(request.getCantidad()) < 0) {
            throw new IllegalStateException(
                    String.format("Stock insuficiente en almacén origen. Disponible: %s, Solicitado: %s", 
                            stockOrigen.getCantidadFisica(), request.getCantidad())
            );
        }
        
        // Restar del almacén origen
        BigDecimal nuevoStockOrigen = stockOrigen.getCantidadFisica().subtract(request.getCantidad());
        stockOrigen.setCantidadFisica(nuevoStockOrigen);
        stockRepository.save(stockOrigen);
        
        // Sumar al almacén destino
        Stock stockDestino = obtenerOCrearStock(request.getAlmacenDestinoId(), request.getProductoId());
        stockDestino.setCantidadFisica(stockDestino.getCantidadFisica().add(request.getCantidad()));
        stockDestino.setCostoUnitario(stockOrigen.getCostoUnitario()); // Mantener mismo costo
        stockRepository.save(stockDestino);
        
        return nuevoStockOrigen;
    }
    
    /**
     * Procesar ajuste de inventario
     */
    private BigDecimal procesarAjuste(Stock stock, CrearMovimientoRequest request) {
        // El ajuste puede ser positivo (aumenta stock) o negativo (disminuye stock)
        // La cantidad en request es absoluta, se establece directamente
        stock.setCantidadFisica(request.getCantidad());
        stockRepository.save(stock);
        
        return request.getCantidad();
    }
    
    /**
     * Actualizar costo promedio del producto
     */
    private void actualizarCostoPromedio(Producto producto, Stock stock) {
        // Calcular costo promedio ponderado
        // TODO: Implementar lógica de costo promedio considerando todos los almacenes
        producto.setCostoPromedio(stock.getCostoUnitario());
        productoRepository.save(producto);
    }
    
    /**
     * Convertir entidad a DTO
     */
    private MovimientoInventarioDTO convertirADTO(MovimientoInventario movimiento) {
        // Obtener producto
        Optional<Producto> producto = productoRepository.findById(movimiento.getProductoId());
        return convertirADTO(movimiento, producto.orElse(null));
    }
    
    /**
     * Convertir entidad a DTO con producto
     */
    private MovimientoInventarioDTO convertirADTO(MovimientoInventario movimiento, Producto producto) {
        return MovimientoInventarioDTO.builder()
                .idMovimiento(movimiento.getIdMovimiento())
                .empresaId(movimiento.getEmpresaId())
                .tipoMovimiento(movimiento.getTipoMovimiento())
                .tipoMovimientoDescripcion(movimiento.getTipoMovimiento().getDescripcion())
                .almacenOrigenId(movimiento.getAlmacenOrigenId())
                .almacenDestinoId(movimiento.getAlmacenDestinoId())
                .productoId(movimiento.getProductoId())
                .productoSku(producto != null ? producto.getSku() : null)
                .productoNombre(producto != null ? producto.getNombre() : null)
                .cantidad(movimiento.getCantidad())
                .costoUnitario(movimiento.getCostoUnitario())
                .costoTotal(movimiento.getCostoTotal())
                .stockAnterior(movimiento.getStockAnterior())
                .stockActual(movimiento.getStockActual())
                .motivo(movimiento.getMotivo())
                .documentoReferencia(movimiento.getDocumentoReferencia())
                .tipoDocumentoReferencia(movimiento.getTipoDocumentoReferencia())
                .loteId(movimiento.getLoteId())
                .serieId(movimiento.getSerieId())
                .usuarioId(movimiento.getUsuarioId())
                .fechaMovimiento(movimiento.getFechaMovimiento())
                .fechaCreacion(movimiento.getFechaCreacion())
                .observaciones(movimiento.getObservaciones())
                .anulado(movimiento.getAnulado())
                .fechaAnulacion(movimiento.getFechaAnulacion())
                .motivoAnulacion(movimiento.getMotivoAnulacion())
                .usuarioAnulacionId(movimiento.getUsuarioAnulacionId())
                .build();
    }
}
