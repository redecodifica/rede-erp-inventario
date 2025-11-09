package com.rede.inventario.service;

import com.rede.inventario.dto.request.ActualizarReservaRequest;
import com.rede.inventario.dto.request.CrearReservaRequest;
import com.rede.inventario.dto.request.LiberarReservaRequest;
import com.rede.inventario.dto.response.ReservaStockDTO;
import com.rede.inventario.entity.Almacen;
import com.rede.inventario.entity.Producto;
import com.rede.inventario.entity.ReservaStock;
import com.rede.inventario.entity.ReservaStock.EstadoReserva;
import com.rede.inventario.entity.Stock;
import com.rede.inventario.repository.AlmacenRepository;
import com.rede.inventario.repository.ProductoRepository;
import com.rede.inventario.repository.ReservaStockRepository;
import com.rede.inventario.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservaStockService {

    private final ReservaStockRepository reservaStockRepository;
    private final StockRepository stockRepository;
    private final ProductoRepository productoRepository;
    private final AlmacenRepository almacenRepository;

    /**
     * RESERVAR STOCK
     * Valida disponibilidad y crea reserva
     */
    @Transactional
    public ReservaStockDTO reservarStock(CrearReservaRequest request, Long empresaId, Long usuarioId) {
        log.info("🔒 Reservando stock - Producto: {}, Almacén: {}, Cantidad: {}", 
            request.getProductoId(), request.getAlmacenId(), request.getCantidad());

        // 1. Validar producto
        Producto producto = productoRepository.findById(request.getProductoId())
            .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

        if (!producto.getEmpresaId().equals(empresaId)) {
            throw new IllegalArgumentException("Producto no pertenece a la empresa");
        }

        // 2. Validar almacén
        Almacen almacen = almacenRepository.findById(request.getAlmacenId())
            .orElseThrow(() -> new IllegalArgumentException("Almacén no encontrado"));

        if (!almacen.getEmpresaId().equals(empresaId)) {
            throw new IllegalArgumentException("Almacén no pertenece a la empresa");
        }

        // 3. Buscar o validar stock
        Stock stock;
        if (request.getStockId() != null) {
            stock = stockRepository.findById(request.getStockId())
                .orElseThrow(() -> new IllegalArgumentException("Stock no encontrado"));
        } else {
            // Buscar stock por producto y almacén
            stock = stockRepository.findByProductoIdAndAlmacenId(
                request.getProductoId(), 
                request.getAlmacenId()
            ).stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                    "No existe stock para este producto en el almacén especificado"
                ));
        }

        // 4. Calcular stock disponible (física - reservada)
        BigDecimal cantidadReservada = stock.getCantidadReservada() != null 
            ? stock.getCantidadReservada() 
            : BigDecimal.ZERO;
        BigDecimal disponible = stock.getCantidadFisica().subtract(cantidadReservada);

        log.debug("📊 Stock - Física: {}, Reservada: {}, Disponible: {}, Solicitada: {}", 
            stock.getCantidadFisica(), cantidadReservada, disponible, request.getCantidad());

        // 5. Validar disponibilidad
        if (disponible.compareTo(request.getCantidad()) < 0) {
            throw new IllegalArgumentException(String.format(
                "Stock insuficiente. Disponible: %s, Solicitado: %s",
                disponible, request.getCantidad()
            ));
        }

        // 6. Crear reserva
        ReservaStock reserva = ReservaStock.builder()
            .empresaId(empresaId)
            .stockId(stock.getId())
            .productoId(request.getProductoId())
            .almacenId(request.getAlmacenId())
            .tipoReserva(request.getTipoReserva())
            .documentoOrigenTipo(request.getDocumentoOrigenTipo())
            .documentoOrigenId(request.getDocumentoOrigenId())
            .documentoOrigenNumero(request.getDocumentoOrigenNumero())
            .cantidadReservada(request.getCantidad())
            .cantidadLiberada(BigDecimal.ZERO)
            .fechaReserva(LocalDateTime.now())
            .fechaVencimiento(request.getFechaVencimiento())
            .estado(EstadoReserva.ACTIVO)
            .usuarioReservaId(usuarioId)
            .motivoReserva(request.getMotivoReserva())
            .observaciones(request.getObservaciones())
            .build();

        reserva = reservaStockRepository.save(reserva);

        // 7. Actualizar cantidad reservada en Stock
        stock.setCantidadReservada(cantidadReservada.add(request.getCantidad()));
        stockRepository.save(stock);

        log.info("✅ Reserva creada - ID: {}, Nueva cantidad reservada en stock: {}", 
            reserva.getId(), stock.getCantidadReservada());

        return convertToDTO(reserva, producto, almacen);
    }

    /**
     * LIBERAR RESERVA (total o parcial)
     */
    @Transactional
    public ReservaStockDTO liberarReserva(Long reservaId, LiberarReservaRequest request, 
                                          Long empresaId, Long usuarioId) {
        log.info("🔓 Liberando reserva - ID: {}", reservaId);

        // 1. Buscar reserva
        ReservaStock reserva = reservaStockRepository.findByIdAndEmpresaId(reservaId, empresaId)
            .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));

        // 2. Validar estado
        if (reserva.getEstado() != EstadoReserva.ACTIVO) {
            throw new IllegalArgumentException("Solo se pueden liberar reservas activas. Estado actual: " + reserva.getEstado());
        }

        // 3. Calcular cantidad a liberar
        BigDecimal cantidadALiberar = request.getCantidad() != null 
            ? request.getCantidad() 
            : reserva.getCantidadPendiente();

        // 4. Validar cantidad
        if (cantidadALiberar.compareTo(reserva.getCantidadPendiente()) > 0) {
            throw new IllegalArgumentException(String.format(
                "No se puede liberar más de lo pendiente. Pendiente: %s, Solicitado: %s",
                reserva.getCantidadPendiente(), cantidadALiberar
            ));
        }

        // 5. Actualizar reserva
        BigDecimal nuevaCantidadLiberada = reserva.getCantidadLiberada().add(cantidadALiberar);
        reserva.setCantidadLiberada(nuevaCantidadLiberada);
        reserva.setFechaLiberacion(LocalDateTime.now());
        reserva.setUsuarioLiberacionId(usuarioId);
        reserva.setMotivoLiberacion(request.getMotivo());

        // Actualizar observaciones si se proporcionaron
        if (request.getObservaciones() != null && !request.getObservaciones().isBlank()) {
            String obsActuales = reserva.getObservaciones() != null ? reserva.getObservaciones() + "\n" : "";
            reserva.setObservaciones(obsActuales + request.getObservaciones());
        }

        // Si se liberó todo, cambiar estado
        if (nuevaCantidadLiberada.compareTo(reserva.getCantidadReservada()) == 0) {
            reserva.setEstado(EstadoReserva.LIBERADO);
            log.info("📝 Reserva liberada completamente");
        }

        reserva = reservaStockRepository.save(reserva);

        // 6. Actualizar cantidad reservada en Stock
        Stock stock = stockRepository.findById(reserva.getStockId())
            .orElseThrow(() -> new IllegalArgumentException("Stock no encontrado"));

        BigDecimal nuevaCantidadReservada = stock.getCantidadReservada().subtract(cantidadALiberar);
        stock.setCantidadReservada(nuevaCantidadReservada.max(BigDecimal.ZERO));
        stockRepository.save(stock);

        log.info("✅ Reserva liberada - Cantidad: {}, Nueva cantidad reservada en stock: {}", 
            cantidadALiberar, stock.getCantidadReservada());

        Producto producto = productoRepository.findById(reserva.getProductoId()).orElse(null);
        Almacen almacen = almacenRepository.findById(reserva.getAlmacenId()).orElse(null);

        return convertToDTO(reserva, producto, almacen);
    }

    /**
     * CONSUMIR RESERVA (marcar como consumida Y reducir stock físico)
     * Al consumir una reserva se debe:
     * 1. Decrementar cantidad_reservada (ya no está reservado)
     * 2. Decrementar cantidad_fisica (se usó/vendió realmente)
     */
    @Transactional
    public ReservaStockDTO consumirReserva(Long reservaId, Long empresaId, Long usuarioId) {
        log.info("🔥 Consumiendo reserva - ID: {}", reservaId);

        ReservaStock reserva = reservaStockRepository.findByIdAndEmpresaId(reservaId, empresaId)
            .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));

        if (reserva.getEstado() != EstadoReserva.ACTIVO) {
            throw new IllegalArgumentException("Solo se pueden consumir reservas activas");
        }

        // Marcar como consumida
        reserva.setEstado(EstadoReserva.CONSUMIDO);
        reserva.setFechaLiberacion(LocalDateTime.now());
        reserva.setUsuarioLiberacionId(usuarioId);

        reserva = reservaStockRepository.save(reserva);

        // Actualizar Stock: decrementar RESERVADA y FÍSICA
        Stock stock = stockRepository.findById(reserva.getStockId())
            .orElseThrow(() -> new IllegalArgumentException("Stock no encontrado"));

        BigDecimal cantidadConsumida = reserva.getCantidadPendiente();
        
        // 1. Decrementar cantidad reservada (ya no está reservado)
        BigDecimal nuevaCantidadReservada = stock.getCantidadReservada().subtract(cantidadConsumida);
        stock.setCantidadReservada(nuevaCantidadReservada.max(BigDecimal.ZERO));
        
        // 2. Decrementar cantidad física (se usó/vendió realmente)
        BigDecimal nuevaCantidadFisica = stock.getCantidadFisica().subtract(cantidadConsumida);
        stock.setCantidadFisica(nuevaCantidadFisica.max(BigDecimal.ZERO));
        
        stockRepository.save(stock);

        log.info("✅ Reserva consumida - Stock actualizado: Física: {} → {}, Reservada: {} → {}", 
            stock.getCantidadFisica().add(cantidadConsumida), stock.getCantidadFisica(),
            stock.getCantidadReservada().add(cantidadConsumida), stock.getCantidadReservada());

        Producto producto = productoRepository.findById(reserva.getProductoId()).orElse(null);
        Almacen almacen = almacenRepository.findById(reserva.getAlmacenId()).orElse(null);

        return convertToDTO(reserva, producto, almacen);
    }

    /**
     * CONSULTAR RESERVA
     */
    @Transactional(readOnly = true)
    public ReservaStockDTO consultarReserva(Long reservaId, Long empresaId) {
        ReservaStock reserva = reservaStockRepository.findByIdAndEmpresaId(reservaId, empresaId)
            .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));

        Producto producto = productoRepository.findById(reserva.getProductoId()).orElse(null);
        Almacen almacen = almacenRepository.findById(reserva.getAlmacenId()).orElse(null);

        return convertToDTO(reserva, producto, almacen);
    }

    /**
     * LISTAR RESERVAS ACTIVAS
     */
    @Transactional(readOnly = true)
    public List<ReservaStockDTO> listarReservasActivas(Long empresaId, Long productoId, Long almacenId) {
        List<ReservaStock> reservas;

        if (productoId != null && almacenId != null) {
            // Buscar por producto y almacén
            reservas = reservaStockRepository.findByEmpresaIdAndProductoIdAndEstado(
                empresaId, productoId, EstadoReserva.ACTIVO
            );
        } else if (productoId != null) {
            reservas = reservaStockRepository.findByProductoIdAndEstado(productoId, EstadoReserva.ACTIVO);
        } else if (almacenId != null) {
            reservas = reservaStockRepository.findByAlmacenIdAndEstado(almacenId, EstadoReserva.ACTIVO);
        } else {
            reservas = reservaStockRepository.findByEmpresaIdAndEstado(empresaId, EstadoReserva.ACTIVO);
        }

        return reservas.stream()
            .map(reserva -> {
                Producto producto = productoRepository.findById(reserva.getProductoId()).orElse(null);
                Almacen almacen = almacenRepository.findById(reserva.getAlmacenId()).orElse(null);
                return convertToDTO(reserva, producto, almacen);
            })
            .collect(Collectors.toList());
    }

    /**
     * EXPIRAR RESERVAS VENCIDAS (ejecutar periódicamente)
     */
    @Transactional
    public int expirarReservasVencidas() {
        log.info("⏰ Ejecutando expiración automática de reservas vencidas");

        List<ReservaStock> reservasVencidas = reservaStockRepository.findReservasVencidas(LocalDateTime.now());

        for (ReservaStock reserva : reservasVencidas) {
            log.warn("⚠️ Reserva vencida - ID: {}, Producto: {}, Vencimiento: {}", 
                reserva.getId(), reserva.getProductoId(), reserva.getFechaVencimiento());

            // Cambiar estado a VENCIDO
            reserva.setEstado(EstadoReserva.VENCIDO);
            reserva.setFechaLiberacion(LocalDateTime.now());
            reserva.setMotivoLiberacion("Expiración automática por vencimiento");

            // Actualizar cantidad reservada en Stock
            Stock stock = stockRepository.findById(reserva.getStockId()).orElse(null);
            if (stock != null) {
                BigDecimal pendiente = reserva.getCantidadPendiente();
                BigDecimal nuevaCantidadReservada = stock.getCantidadReservada().subtract(pendiente);
                stock.setCantidadReservada(nuevaCantidadReservada.max(BigDecimal.ZERO));
                stockRepository.save(stock);
            }

            reservaStockRepository.save(reserva);
        }

        log.info("✅ Reservas expiradas: {}", reservasVencidas.size());
        return reservasVencidas.size();
    }

    /**
     * ACTUALIZAR RESERVA (extender vencimiento, observaciones)
     */
    @Transactional
    public ReservaStockDTO actualizarReserva(Long reservaId, ActualizarReservaRequest request, Long empresaId) {
        ReservaStock reserva = reservaStockRepository.findByIdAndEmpresaId(reservaId, empresaId)
            .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));

        if (reserva.getEstado() != EstadoReserva.ACTIVO) {
            throw new IllegalArgumentException("Solo se pueden actualizar reservas activas");
        }

        if (request.getNuevaFechaVencimiento() != null) {
            reserva.setFechaVencimiento(request.getNuevaFechaVencimiento());
        }

        if (request.getObservaciones() != null && !request.getObservaciones().isBlank()) {
            String obsActuales = reserva.getObservaciones() != null ? reserva.getObservaciones() + "\n" : "";
            reserva.setObservaciones(obsActuales + request.getObservaciones());
        }

        reserva = reservaStockRepository.save(reserva);

        Producto producto = productoRepository.findById(reserva.getProductoId()).orElse(null);
        Almacen almacen = almacenRepository.findById(reserva.getAlmacenId()).orElse(null);

        return convertToDTO(reserva, producto, almacen);
    }

    /**
     * Convertir Entity a DTO con nombres de producto y almacén
     */
    private ReservaStockDTO convertToDTO(ReservaStock reserva, Producto producto, Almacen almacen) {
        ReservaStockDTO dto = ReservaStockDTO.fromEntity(reserva);

        if (producto != null) {
            dto.setProductoNombre(producto.getNombre());
            dto.setProductoCodigo(producto.getCodigo());
        }

        if (almacen != null) {
            dto.setAlmacenNombre(almacen.getNombre());
        }

        return dto;
    }
}
