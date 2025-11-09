package com.rede.inventario.service;

import com.rede.inventario.dto.KardexDTO;
import com.rede.inventario.dto.KardexResumenDTO;
import com.rede.inventario.entity.*;
import com.rede.inventario.entity.MovimientoInventario.TipoMovimiento;
import com.rede.inventario.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service: Kardex
 * Gestión del Kardex valorizado con método de costeo promedio ponderado
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KardexService {

    private final KardexRepository kardexRepository;
    private final ProductoRepository productoRepository;
    private final AlmacenRepository almacenRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final StockRepository stockRepository;

    /**
     * Obtiene el kardex de un producto (todos los almacenes)
     */
    @Transactional(readOnly = true)
    public Page<KardexDTO> getKardexPorProducto(Long productoId, Pageable pageable) {
        log.info("Consultando kardex del producto: {}", productoId);
        
        Page<Kardex> kardexPage = kardexRepository.findByProductoIdOrderByFechaMovimientoDesc(
                productoId, pageable);
        
        List<KardexDTO> kardexDTOs = kardexPage.getContent().stream()
                .map(this::convertirADTO)
                .toList();
        
        return new PageImpl<>(kardexDTOs, pageable, kardexPage.getTotalElements());
    }

    /**
     * Obtiene el kardex de un producto en un almacén específico
     */
    @Transactional(readOnly = true)
    public Page<KardexDTO> getKardexPorProductoYAlmacen(
            Long productoId, 
            Long almacenId, 
            Pageable pageable) {
        
        log.info("Consultando kardex del producto {} en almacén {}", productoId, almacenId);
        
        Page<Kardex> kardexPage = kardexRepository.findByProductoIdAndAlmacenIdOrderByFechaMovimientoDesc(
                productoId, almacenId, pageable);
        
        List<KardexDTO> kardexDTOs = kardexPage.getContent().stream()
                .map(this::convertirADTO)
                .toList();
        
        return new PageImpl<>(kardexDTOs, pageable, kardexPage.getTotalElements());
    }

    /**
     * Obtiene el kardex valorizado con resumen
     */
    @Transactional(readOnly = true)
    public KardexResumenDTO getKardexValorizado(
            Long productoId,
            Long almacenId,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin) {
        
        log.info("Generando kardex valorizado - Producto: {}, Almacén: {}, Desde: {}, Hasta: {}", 
                 productoId, almacenId, fechaInicio, fechaFin);
        
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + productoId));
        
        Almacen almacen = almacenRepository.findById(almacenId)
                .orElseThrow(() -> new RuntimeException("Almacén no encontrado: " + almacenId));
        
        // Obtener movimientos en el rango de fechas
        List<Kardex> movimientos = kardexRepository.findByProductoIdAndAlmacenIdOrderByFechaMovimientoDesc(
                productoId, almacenId, Pageable.unpaged()).getContent();
        
        // Filtrar por fechas
        List<Kardex> movimientosPeriodo = movimientos.stream()
                .filter(k -> !k.getFechaMovimiento().isBefore(fechaInicio) 
                          && !k.getFechaMovimiento().isAfter(fechaFin))
                .toList();
        
        // Calcular stock inicial (movimientos antes de la fecha inicio)
        BigDecimal stockInicial = calcularStockInicial(productoId, almacenId, fechaInicio);
        BigDecimal valorInicial = calcularValorInicial(productoId, almacenId, fechaInicio);
        
        // Calcular totales
        BigDecimal totalEntradas = movimientosPeriodo.stream()
                .map(Kardex::getCantidadEntrada)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal valorEntradas = movimientosPeriodo.stream()
                .map(Kardex::getCostoEntrada)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalSalidas = movimientosPeriodo.stream()
                .map(Kardex::getCantidadSalida)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal valorSalidas = movimientosPeriodo.stream()
                .map(Kardex::getCostoSalida)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Stock final
        BigDecimal stockFinal = stockInicial.add(totalEntradas).subtract(totalSalidas);
        BigDecimal valorFinal = valorInicial.add(valorEntradas).subtract(valorSalidas);
        BigDecimal costoPromedioFinal = stockFinal.compareTo(BigDecimal.ZERO) > 0
                ? valorFinal.divide(stockFinal, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        
        // Convertir movimientos a DTOs
        List<KardexDTO> movimientosDTO = movimientosPeriodo.stream()
                .map(this::convertirADTO)
                .toList();
        
        return KardexResumenDTO.builder()
                .productoId(producto.getId())
                .productoSku(producto.getSku())
                .productoNombre(producto.getNombre())
                .unidadMedida(producto.getUnidadStockId() != null 
                        ? producto.getUnidadStockId().toString() : "")
                .almacenId(almacen.getId())
                .almacenNombre(almacen.getNombre())
                .fechaInicio(fechaInicio)
                .fechaFin(fechaFin)
                .stockInicial(stockInicial)
                .valorInicial(valorInicial)
                .totalEntradas(totalEntradas)
                .valorEntradas(valorEntradas)
                .totalSalidas(totalSalidas)
                .valorSalidas(valorSalidas)
                .stockFinal(stockFinal)
                .valorFinal(valorFinal)
                .costoPromedioFinal(costoPromedioFinal)
                .totalMovimientos(movimientosPeriodo.size())
                .movimientos(movimientosDTO)
                .metodoCosteo("PROMEDIO_PONDERADO")
                .build();
    }

    /**
     * Registra un movimiento en el Kardex
     * Se llama automáticamente desde MovimientoInventarioService
     */
    @Transactional
    public void registrarMovimiento(MovimientoInventario movimiento) {
        log.info("Registrando movimiento en Kardex: {}", movimiento.getIdMovimiento());
        
        Long almacenId = movimiento.getAlmacenOrigenId();
        Long productoId = movimiento.getProductoId();
        
        // Validar que tengamos los datos mínimos necesarios
        if (almacenId == null || productoId == null) {
            log.warn("⚠️ Movimiento {} no tiene almacenId o productoId, se omite", 
                     movimiento.getIdMovimiento());
            return;
        }
        
        // Obtener último registro del kardex para calcular saldos
        Kardex ultimoKardex = kardexRepository.findUltimoMovimiento(productoId, almacenId);
        
        BigDecimal saldoCantidadAnterior = ultimoKardex != null 
                ? ultimoKardex.getCantidadSaldo() 
                : BigDecimal.ZERO;
        
        BigDecimal saldoCostoAnterior = ultimoKardex != null 
                ? ultimoKardex.getCostoSaldo() 
                : BigDecimal.ZERO;
        
        // Calcular según tipo de movimiento
        BigDecimal cantidadEntrada = BigDecimal.ZERO;
        BigDecimal cantidadSalida = BigDecimal.ZERO;
        BigDecimal costoEntrada = BigDecimal.ZERO;
        BigDecimal costoSalida = BigDecimal.ZERO;
        
        // SEGURIDAD: Si no hay costo unitario en el movimiento, buscar del producto
        BigDecimal costoUnitarioMovimiento = movimiento.getCostoUnitario();
        
        if (costoUnitarioMovimiento == null || costoUnitarioMovimiento.compareTo(BigDecimal.ZERO) == 0) {
            Producto producto = productoRepository.findById(productoId).orElse(null);
            if (producto != null && producto.getPrecioCompra() != null) {
                costoUnitarioMovimiento = producto.getPrecioCompra(); // Retorna costoPromedio
                log.debug("Usando costo promedio del producto: {}", costoUnitarioMovimiento);
            } else {
                costoUnitarioMovimiento = BigDecimal.ZERO;
                log.warn("⚠️ No se encontró costo para producto {}, usando 0", productoId);
            }
        }
        
        BigDecimal costoTotalMovimiento = movimiento.getCostoTotal() != null 
                ? movimiento.getCostoTotal() 
                : BigDecimal.ZERO;
        
        switch (movimiento.getTipoMovimiento()) {
            case INGRESO -> {
                cantidadEntrada = movimiento.getCantidad();
                costoEntrada = costoTotalMovimiento.compareTo(BigDecimal.ZERO) > 0
                        ? costoTotalMovimiento
                        : cantidadEntrada.multiply(costoUnitarioMovimiento);
            }
            case SALIDA, AJUSTE -> {
                if (movimiento.getCantidad().compareTo(saldoCantidadAnterior) > 0) {
                    // Es un ajuste positivo
                    cantidadEntrada = movimiento.getCantidad().subtract(saldoCantidadAnterior);
                    costoEntrada = cantidadEntrada.multiply(costoUnitarioMovimiento);
                } else {
                    // Es una salida normal o ajuste negativo
                    cantidadSalida = movimiento.getCantidad();
                    // Calcular costo de salida con promedio ponderado
                    BigDecimal costoUnitarioProm = saldoCantidadAnterior.compareTo(BigDecimal.ZERO) > 0
                            ? saldoCostoAnterior.divide(saldoCantidadAnterior, 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    costoSalida = cantidadSalida.multiply(costoUnitarioProm);
                }
            }
            case TRANSFERENCIA -> {
                cantidadSalida = movimiento.getCantidad();
                BigDecimal costoUnitarioProm = saldoCantidadAnterior.compareTo(BigDecimal.ZERO) > 0
                        ? saldoCostoAnterior.divide(saldoCantidadAnterior, 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                costoSalida = cantidadSalida.multiply(costoUnitarioProm);
            }
        }
        
        // Calcular saldo
        BigDecimal saldoCantidad = saldoCantidadAnterior.add(cantidadEntrada).subtract(cantidadSalida);
        BigDecimal saldoCosto = saldoCostoAnterior.add(costoEntrada).subtract(costoSalida);
        BigDecimal costoUnitarioProm = saldoCantidad.compareTo(BigDecimal.ZERO) > 0
                ? saldoCosto.divide(saldoCantidad, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        
        // Crear registro de kardex
        Kardex kardex = Kardex.builder()
                .empresaId(movimiento.getEmpresaId())
                .almacenId(almacenId)
                .productoId(productoId)
                .movimientoInventarioId(movimiento.getIdMovimiento())
                .tipoMovimiento(movimiento.getTipoMovimiento().name())
                .tipoOperacion(obtenerTipoOperacion(movimiento))
                .fechaMovimiento(movimiento.getFechaMovimiento())
                .cantidadEntrada(cantidadEntrada)
                .cantidadSalida(cantidadSalida)
                .cantidadSaldo(saldoCantidad)
                .costoUnitario(costoUnitarioProm)
                .costoEntrada(costoEntrada)
                .costoSalida(costoSalida)
                .costoSaldo(saldoCosto)
                .numeroDocumento(movimiento.getDocumentoReferencia())
                .observaciones(movimiento.getObservaciones())
                .build();
        
        kardexRepository.save(kardex);
        
        // Si es transferencia, registrar entrada en almacén destino
        if (movimiento.getTipoMovimiento() == TipoMovimiento.TRANSFERENCIA 
                && movimiento.getAlmacenDestinoId() != null) {
            registrarEntradaPorTransferencia(movimiento, costoUnitarioProm);
        }
        
        log.info("Movimiento registrado en Kardex correctamente");
    }

    /**
     * Registra la entrada en el almacén destino de una transferencia
     */
    private void registrarEntradaPorTransferencia(MovimientoInventario movimiento, BigDecimal costoUnitario) {
        Long almacenDestinoId = movimiento.getAlmacenDestinoId();
        Long productoId = movimiento.getProductoId();
        
        Kardex ultimoKardex = kardexRepository.findUltimoMovimiento(productoId, almacenDestinoId);
        
        BigDecimal saldoCantidadAnterior = ultimoKardex != null 
                ? ultimoKardex.getCantidadSaldo() 
                : BigDecimal.ZERO;
        
        BigDecimal saldoCostoAnterior = ultimoKardex != null 
                ? ultimoKardex.getCostoSaldo() 
                : BigDecimal.ZERO;
        
        BigDecimal cantidadEntrada = movimiento.getCantidad();
        BigDecimal costoEntrada = cantidadEntrada.multiply(costoUnitario);
        
        BigDecimal saldoCantidad = saldoCantidadAnterior.add(cantidadEntrada);
        BigDecimal saldoCosto = saldoCostoAnterior.add(costoEntrada);
        BigDecimal costoUnitarioProm = saldoCantidad.compareTo(BigDecimal.ZERO) > 0
                ? saldoCosto.divide(saldoCantidad, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        
        Kardex kardexDestino = Kardex.builder()
                .empresaId(movimiento.getEmpresaId())
                .almacenId(almacenDestinoId)
                .productoId(productoId)
                .movimientoInventarioId(movimiento.getIdMovimiento())
                .tipoMovimiento("INGRESO")
                .tipoOperacion("TRANSFERENCIA_ENTRADA")
                .fechaMovimiento(movimiento.getFechaMovimiento())
                .cantidadEntrada(cantidadEntrada)
                .cantidadSalida(BigDecimal.ZERO)
                .cantidadSaldo(saldoCantidad)
                .costoUnitario(costoUnitarioProm)
                .costoEntrada(costoEntrada)
                .costoSalida(BigDecimal.ZERO)
                .costoSaldo(saldoCosto)
                .numeroDocumento(movimiento.getDocumentoReferencia())
                .observaciones("Entrada por transferencia desde almacén " + movimiento.getAlmacenOrigenId())
                .build();
        
        kardexRepository.save(kardexDestino);
    }

    /**
     * Determina el tipo de operación según el contexto
     */
    private String obtenerTipoOperacion(MovimientoInventario movimiento) {
        return switch (movimiento.getTipoMovimiento()) {
            case INGRESO -> "COMPRA";
            case SALIDA -> "VENTA";
            case TRANSFERENCIA -> "TRANSFERENCIA_SALIDA";
            case AJUSTE -> "AJUSTE_INVENTARIO";
        };
    }

    /**
     * Calcula el stock inicial antes de una fecha
     */
    private BigDecimal calcularStockInicial(Long productoId, Long almacenId, LocalDateTime fecha) {
        Kardex ultimoKardex = kardexRepository.findUltimoMovimiento(productoId, almacenId);
        
        if (ultimoKardex == null || ultimoKardex.getFechaMovimiento().isAfter(fecha)) {
            return BigDecimal.ZERO;
        }
        
        return ultimoKardex.getCantidadSaldo();
    }

    /**
     * Calcula el valor inicial antes de una fecha
     */
    private BigDecimal calcularValorInicial(Long productoId, Long almacenId, LocalDateTime fecha) {
        Kardex ultimoKardex = kardexRepository.findUltimoMovimiento(productoId, almacenId);
        
        if (ultimoKardex == null || ultimoKardex.getFechaMovimiento().isAfter(fecha)) {
            return BigDecimal.ZERO;
        }
        
        return ultimoKardex.getCostoSaldo();
    }

    /**
     * Convierte una entidad Kardex a DTO
     */
    private KardexDTO convertirADTO(Kardex kardex) {
        Producto producto = productoRepository.findById(kardex.getProductoId()).orElse(null);
        Almacen almacen = almacenRepository.findById(kardex.getAlmacenId()).orElse(null);
        
        return KardexDTO.builder()
                .id(kardex.getId())
                .empresaId(kardex.getEmpresaId())
                .fechaMovimiento(kardex.getFechaMovimiento())
                .tipoMovimiento(kardex.getTipoMovimiento())
                .tipoOperacion(kardex.getTipoOperacion())
                .numeroDocumento(kardex.getNumeroDocumento())
                .observaciones(kardex.getObservaciones())
                .productoId(kardex.getProductoId())
                .productoSku(producto != null ? producto.getSku() : "")
                .productoNombre(producto != null ? producto.getNombre() : "")
                .almacenId(kardex.getAlmacenId())
                .almacenNombre(almacen != null ? almacen.getNombre() : "")
                .cantidadEntrada(kardex.getCantidadEntrada())
                .costoUnitarioEntrada(kardex.getCostoUnitario())
                .costoTotalEntrada(kardex.getCostoEntrada())
                .cantidadSalida(kardex.getCantidadSalida())
                .costoUnitarioSalida(kardex.getCostoUnitario())
                .costoTotalSalida(kardex.getCostoSalida())
                .cantidadSaldo(kardex.getCantidadSaldo())
                .costoUnitarioPromedio(kardex.getCostoUnitario())
                .costoTotalSaldo(kardex.getCostoSaldo())
                .fechaRegistro(kardex.getFechaRegistro())
                .usuarioId(kardex.getUsuarioId())
                .build();
    }

    /**
     * Regenera el Kardex completo a partir de los movimientos existentes
     * USAR SOLO UNA VEZ para poblar kardex desde movimientos históricos
     */
    @Transactional
    public void regenerarKardexCompleto() {
        log.info("🔄 Iniciando regeneración completa del Kardex...");
        
        // 1. LIMPIAR tabla kardex
        log.info("🗑️ Limpiando registros existentes en kardex...");
        kardexRepository.deleteAll();
        log.info("✅ Tabla kardex limpiada");
        
        // 2. OBTENER todos los movimientos ordenados por fecha
        log.info("📦 Obteniendo todos los movimientos de inventario...");
        List<MovimientoInventario> movimientos = movimientoRepository
                .findAllByOrderByFechaMovimientoAsc();
        
        log.info("📊 Total de movimientos encontrados: {}", movimientos.size());
        
        // 3. PROCESAR cada movimiento
        int procesados = 0;
        int errores = 0;
        
        for (MovimientoInventario movimiento : movimientos) {
            try {
                registrarMovimiento(movimiento);
                procesados++;
                
                if (procesados % 100 == 0) {
                    log.info("⏳ Procesados {}/{} movimientos...", procesados, movimientos.size());
                }
            } catch (Exception e) {
                errores++;
                log.error("❌ Error al procesar movimiento ID {}: {}", 
                         movimiento.getIdMovimiento(), e.getMessage());
            }
        }
        
        log.info("✅ Regeneración completa: {} procesados, {} errores", procesados, errores);
    }
}
