package com.rede.inventario.service;

import com.rede.inventario.config.JwtAuthenticationFilter;
import com.rede.inventario.dto.ProductoDTO;
import com.rede.inventario.dto.ProductoRequest;
import com.rede.inventario.entity.Producto;
import com.rede.inventario.entity.Stock;
import com.rede.inventario.repository.ProductoRepository;
import com.rede.inventario.repository.StockRepository;
import com.rede.inventario.repository.MarcaRepository;
import com.rede.inventario.repository.UnidadMedidaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service: Gestión de Productos
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final StockRepository stockRepository;
    private final MarcaRepository marcaRepository;
    private final UnidadMedidaRepository unidadMedidaRepository;

    /**
     * Obtener empresa_id del JWT
     */
    // TODO: TEMPORAL - Para testing sin JWT
    private Long getEmpresaIdFromToken() {
        return 1L; // Hardcoded para pruebas
    }

    /**
     * Listar productos con paginación
     */
    @Transactional(readOnly = true)
    public Page<ProductoDTO> listarProductos(Long empresaId, Boolean activo, Pageable pageable) {
        if (activo != null) {
            String estado = activo ? "ACTIVO" : "INACTIVO";
            return productoRepository.findByEmpresaIdAndEstado(empresaId, estado, pageable)
                    .map(this::convertirADTO);
        } else {
            // Si no se especifica, devolver todos
            return productoRepository.findByEmpresaId(empresaId, pageable)
                    .map(this::convertirADTO);
        }
    }

    /**
     * Buscar productos por nombre o código
     */
    @Transactional(readOnly = true)
    public Page<ProductoDTO> buscarProductos(String busqueda, Pageable pageable) {
        Long empresaId = getEmpresaIdFromToken();
        return productoRepository.buscarProductos(empresaId, busqueda, pageable)
                .map(this::convertirADTO);
    }

    /**
     * Obtener producto por ID
     */
    @Transactional(readOnly = true)
    public ProductoDTO obtenerPorId(Long id) {
        Long empresaId = getEmpresaIdFromToken();
        Producto producto = productoRepository.findById(id)
                .filter(p -> p.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        return convertirADTO(producto);
    }

    /**
     * Crear nuevo producto
     */
    @Transactional
    public ProductoDTO crearProducto(ProductoRequest request) {
        Long empresaId = getEmpresaIdFromToken();

        // Validar SKU único
        if (productoRepository.existsByEmpresaIdAndSku(empresaId, request.getCodigo())) {
            throw new RuntimeException("Ya existe un producto con el código: " + request.getCodigo());
        }

        Producto producto = Producto.builder()
                .empresaId(empresaId)
                .sku(request.getCodigo()) // SKU es el código principal
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                // categoriaId eliminado: ahora se usa ProductoCategoria
                .marcaId(request.getMarcaId())
                .codigoSunat(request.getCodigoSunat())
                .tipoProducto(request.getTipoProducto())
                .tipoAfectacionIgv(request.getTipoAfectacionIgv())
                .precioVenta(request.getPrecioVenta())
                .stockMinimo(request.getStockMinimo())
                .stockMaximo(request.getStockMaximo())
                // Control de inventario
                .manejaStock(true) // Por defecto todos los productos manejan stock
                .manejaLotes(request.getControlLote())
                .manejaSeries(request.getControlSerie())
                .permitirDecimales(request.getPermiteDecimales())
                // Impuestos
                .afectoIgv(true) // Por defecto afecto a IGV
                // Mapear unidadMedidaId a las 3 unidades (compra, venta, stock)
                .unidadCompraId(request.getUnidadMedidaId())
                .unidadVentaId(request.getUnidadMedidaId())
                .unidadStockId(request.getUnidadMedidaId())
                // Mapear precioCompra a costoPromedio
                .costoPromedio(request.getPrecioCompra())
                // Mapear monedaId (Long) a monedaCodigo (String)
                .monedaCodigo(request.getMonedaId() != null ? (request.getMonedaId() == 1 ? "PEN" : "USD") : "PEN")
                .estado(request.getActivo() != null && request.getActivo() ? "ACTIVO" : "INACTIVO")
                .build();

        producto = productoRepository.save(producto);
        log.info("Producto creado: {} - {}", producto.getSku(), producto.getNombre());

        return convertirADTO(producto);
    }

    /**
     * Actualizar producto
     */
    @Transactional
    public ProductoDTO actualizarProducto(Long id, ProductoRequest request) {
        Long empresaId = getEmpresaIdFromToken();

        Producto producto = productoRepository.findById(id)
                .filter(p -> p.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        // Validar SKU único si cambió
        if (!producto.getSku().equals(request.getCodigo()) &&
            productoRepository.existsByEmpresaIdAndSku(empresaId, request.getCodigo())) {
            throw new RuntimeException("Ya existe un producto con el código: " + request.getCodigo());
        }

        // Actualizar campos básicos
        producto.setSku(request.getCodigo());
        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        // producto.setCategoriaId eliminado: ahora se usa ProductoCategoria
        producto.setMarcaId(request.getMarcaId());
        producto.setCodigoSunat(request.getCodigoSunat());
        producto.setTipoProducto(request.getTipoProducto());
        producto.setTipoAfectacionIgv(request.getTipoAfectacionIgv());
        
        // Actualizar las 3 unidades de medida (compra, venta, stock)
        producto.setUnidadCompraId(request.getUnidadMedidaId());
        producto.setUnidadVentaId(request.getUnidadMedidaId());
        producto.setUnidadStockId(request.getUnidadMedidaId());
        
        // Actualizar precios y costos
        producto.setCostoPromedio(request.getPrecioCompra());
        producto.setPrecioVenta(request.getPrecioVenta());
        
        // Convertir monedaId (Long) a monedaCodigo (String)
        Long monedaId = request.getMonedaId();
        String monedaCodigo = (monedaId != null && monedaId == 1) ? "PEN" : "USD";
        producto.setMonedaCodigo(monedaCodigo);
        
        // Actualizar stock y controles
        producto.setStockMinimo(request.getStockMinimo());
        producto.setStockMaximo(request.getStockMaximo());
        producto.setManejaStock(true); // NOT NULL en BD
        producto.setManejaLotes(request.getControlLote());
        producto.setManejaSeries(request.getControlSerie());
        producto.setPermitirDecimales(request.getPermiteDecimales());
        producto.setAfectoIgv(true); // NOT NULL en BD
        producto.setImagenUrl(request.getImagenUrl());
        
        // Actualizar estado
        Boolean activo = request.getActivo();
        producto.setEstado(activo != null && activo ? "ACTIVO" : "INACTIVO");

        producto = productoRepository.save(producto);
        log.info("Producto actualizado: {} - {}", producto.getSku(), producto.getNombre());

        return convertirADTO(producto);
    }

    /**
     * Eliminar producto (soft delete)
     */
    @Transactional
    public void eliminarProducto(Long id) {
        Long empresaId = getEmpresaIdFromToken();

        Producto producto = productoRepository.findById(id)
                .filter(p -> p.getEmpresaId().equals(empresaId))
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        producto.setEstado("INACTIVO");
        productoRepository.save(producto);
        log.info("Producto eliminado (soft): {} - {}", producto.getSku(), producto.getNombre());
    }

    /**
     * Obtener productos con stock bajo
     */
    @Transactional(readOnly = true)
    public List<ProductoDTO> obtenerProductosStockBajo() {
        Long empresaId = getEmpresaIdFromToken();
        return productoRepository.findProductosStockBajo(empresaId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    /**
     * Convertir Entity a DTO
     */
    private ProductoDTO convertirADTO(Producto producto) {
        // Obtener stock total del producto
        List<Stock> stocks = stockRepository.findByProductoId(producto.getId());
        BigDecimal stockTotal = stocks.stream()
                .map(Stock::getCantidadActual)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal stockDisponible = stocks.stream()
                .map(Stock::getCantidadDisponible)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Obtener nombre de la marca si existe
        String marcaNombre = null;
        if (producto.getMarcaId() != null) {
            marcaNombre = marcaRepository.findById(producto.getMarcaId())
                    .map(marca -> marca.getNombre())
                    .orElse(null);
        }

        // Obtener código de la unidad de medida si existe
        String unidadMedidaCodigo = null;
        if (producto.getUnidadMedidaId() != null) {
            unidadMedidaCodigo = unidadMedidaRepository.findById(producto.getUnidadMedidaId())
                    .map(unidad -> unidad.getCodigo())
                    .orElse(null);
        }

        return ProductoDTO.builder()
                .id(producto.getId())
                .empresaId(producto.getEmpresaId())
                .codigo(producto.getCodigo())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                // .categoriaId eliminado: ahora se usa ProductoCategoria
                .marcaId(producto.getMarcaId())
                .marcaNombre(marcaNombre)
                .codigoSunat(producto.getCodigoSunat())
                .tipoProducto(producto.getTipoProducto())
                .tipoAfectacionIgv(producto.getTipoAfectacionIgv())
                .unidadMedidaId(producto.getUnidadMedidaId())
                .unidadMedidaCodigo(unidadMedidaCodigo)
                .precioCompra(producto.getPrecioCompra())
                .precioVenta(producto.getPrecioVenta())
                .monedaId(producto.getMonedaId())
                .stockMinimo(producto.getStockMinimo())
                .stockMaximo(producto.getStockMaximo())
                .controlLote(producto.getControlLote())
                .controlSerie(producto.getControlSerie())
                .permiteDecimales(producto.getPermiteDecimales())
                .imagenUrl(producto.getImagenUrl())
                .activo("ACTIVO".equals(producto.getEstado()))
                .stockActual(stockTotal)
                .stockDisponible(stockDisponible)
                .build();
    }
}
