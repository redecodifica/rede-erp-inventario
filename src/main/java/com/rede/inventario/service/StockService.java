package com.rede.inventario.service;

import com.rede.inventario.config.JwtAuthenticationFilter;
import com.rede.inventario.dto.StockDTO;
import com.rede.inventario.entity.Stock;
import com.rede.inventario.repository.StockRepository;
import com.rede.inventario.repository.ProductoRepository;
import com.rede.inventario.repository.AlmacenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service: Gestión de Stock
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StockService {

    private final StockRepository stockRepository;
    private final ProductoRepository productoRepository;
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

    /**
     * Obtener stock de un producto en un almacén específico
     */
    @Transactional(readOnly = true)
    public StockDTO obtenerStockPorAlmacenYProducto(Long almacenId, Long productoId) {
        Long empresaId = getEmpresaIdFromToken();
        
        Stock stock = stockRepository.findByAlmacenIdAndProductoId(almacenId, productoId)
                .orElseThrow(() -> new RuntimeException("No se encontró stock para el producto en este almacén"));
        
        return convertirADTO(stock);
    }

    /**
     * Obtener todo el stock de un producto en todos los almacenes
     */
    @Transactional(readOnly = true)
    public List<StockDTO> obtenerStockPorProducto(Long productoId) {
        Long empresaId = getEmpresaIdFromToken();
        
        // Verificar que el producto pertenece a la empresa
        productoRepository.findById(productoId)
                .filter(p -> p.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        
        return stockRepository.findByProductoId(productoId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener todos los productos con stock en un almacén
     */
    @Transactional(readOnly = true)
    public List<StockDTO> obtenerStockPorAlmacen(Long almacenId) {
        Long empresaId = getEmpresaIdFromToken();
        
        // Verificar que el almacén pertenece a la empresa
        almacenRepository.findById(almacenId)
                .filter(a -> a.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Almacén no encontrado"));
        
        return stockRepository.findByAlmacenId(almacenId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener productos con stock disponible en un almacén
     */
    @Transactional(readOnly = true)
    public List<StockDTO> obtenerStockDisponible(Long almacenId) {
        Long empresaId = getEmpresaIdFromToken();
        
        almacenRepository.findById(almacenId)
                .filter(a -> a.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Almacén no encontrado"));
        
        return stockRepository.findStockDisponibleEnAlmacen(almacenId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Reservar stock (para ventas/producción)
     */
    @Transactional
    public void reservarStock(Long almacenId, Long productoId, BigDecimal cantidad) {
        Long empresaId = getEmpresaIdFromToken();
        
        Stock stock = stockRepository.findByAlmacenIdAndProductoId(almacenId, productoId)
                .orElseThrow(() -> new RuntimeException("No hay stock del producto en este almacén"));
        
        // Validar disponibilidad
        if (stock.getCantidadDisponible().compareTo(cantidad) < 0) {
            throw new RuntimeException(
                String.format("Stock insuficiente. Disponible: %s, Solicitado: %s", 
                    stock.getCantidadDisponible(), cantidad)
            );
        }
        
        // Incrementar reserva
        stockRepository.incrementarReserva(almacenId, productoId, cantidad);
        
        log.info("Stock reservado: Almacén={}, Producto={}, Cantidad={}", 
                almacenId, productoId, cantidad);
    }

    /**
     * Liberar reserva de stock
     */
    @Transactional
    public void liberarReserva(Long almacenId, Long productoId, BigDecimal cantidad) {
        Long empresaId = getEmpresaIdFromToken();
        
        Stock stock = stockRepository.findByAlmacenIdAndProductoId(almacenId, productoId)
                .orElseThrow(() -> new RuntimeException("No se encontró el stock"));
        
        // Validar que no se libere más de lo reservado
        if (stock.getCantidadReservada().compareTo(cantidad) < 0) {
            throw new RuntimeException("No se puede liberar más de lo reservado");
        }
        
        stockRepository.liberarReserva(almacenId, productoId, cantidad);
        
        log.info("Reserva liberada: Almacén={}, Producto={}, Cantidad={}", 
                almacenId, productoId, cantidad);
    }

    /**
     * Actualizar ubicación física del stock (usa ubicacionId ahora)
     */
    @Transactional
    public StockDTO actualizarUbicacion(Long almacenId, Long productoId, String ubicacionFisica) {
        Long empresaId = getEmpresaIdFromToken();
        
        Stock stock = stockRepository.findByAlmacenIdAndProductoId(almacenId, productoId)
                .orElseThrow(() -> new RuntimeException("No se encontró el stock"));
        
        // TODO: Buscar ubicacionId por nombre o código de ubicación
        // Por ahora solo logueamos, no tenemos repositorio de ubicaciones
        log.warn("actualizarUbicacion llamado pero ubicacionId no implementado. Usar ubicacionId directamente");
        
        stock = stockRepository.save(stock);
        
        log.info("Stock actualizado: Almacén={}, Producto={}", 
                almacenId, productoId);
        
        return convertirADTO(stock);
    }

    /**
     * Verificar disponibilidad de stock
     */
    @Transactional(readOnly = true)
    public boolean verificarDisponibilidad(Long almacenId, Long productoId, BigDecimal cantidad) {
        return stockRepository.findByAlmacenIdAndProductoId(almacenId, productoId)
                .map(stock -> stock.getCantidadDisponible().compareTo(cantidad) >= 0)
                .orElse(false);
    }

    private StockDTO convertirADTO(Stock stock) {
        var producto = productoRepository.findById(stock.getProductoId()).orElse(null);
        var almacen = almacenRepository.findById(stock.getAlmacenId()).orElse(null);
        
        StockDTO dto = StockDTO.builder()
                .id(stock.getId())
                .almacenId(stock.getAlmacenId())
                .almacenNombre(almacen != null ? almacen.getNombre() : null)
                .almacenCodigo(almacen != null ? almacen.getCodigo() : null)
                .productoId(stock.getProductoId())
                .productoNombre(producto != null ? producto.getNombre() : null)
                .productoCodigo(producto != null ? producto.getCodigo() : null)
                .productoSku(producto != null ? producto.getSku() : null)
                .productoCodigoBarras(producto != null ? producto.getCodigoBarras() : null)
                .cantidadActual(stock.getCantidadActual()) // usa método de compatibilidad
                .cantidadReservada(stock.getCantidadReservada())
                .cantidadDisponible(stock.getCantidadDisponible())
                .costoPromedio(stock.getCostoUnitario()) // ahora es costoUnitario en BD
                .costoTotal(stock.getCostoTotal())
                .stockMinimo(producto != null ? producto.getStockMinimo() : null)
                .stockMaximo(producto != null ? producto.getStockMaximo() : null)
                .unidadMedida(producto != null && producto.getUnidadStockId() != null ? producto.getUnidadStockId().toString() : null)
                .ubicacionFisica(null) // TODO: obtener de tabla ubicaciones_almacen por ubicacionId
                .fechaUltimaActualizacion(stock.getFechaUltimaActualizacion())
                .build();
        
        // Calcular estado del stock
        dto.calcularEstadoStock();
        
        return dto;
    }
}
