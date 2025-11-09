package com.rede.inventario.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity: Productos
 * Catálogo completo de productos según schema SQL
 */
@Entity
@Table(name = "productos", schema = "inventario")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    // categoriaId eliminado: ahora se usa ProductoCategoria (muchos-a-muchos)

    @Column(name = "marca_id")
    private Long marcaId;

    // === CÓDIGOS DE IDENTIFICACIÓN ===
    @Column(name = "sku", length = 50)
    private String sku;

    @Column(name = "codigo_barras", length = 50)
    private String codigoBarras;

    @Column(name = "codigo_fabricante", length = 100)
    private String codigoFabricante;

    @Column(name = "codigo_sunat", length = 10)
    private String codigoSunat; // Catálogo 25 SUNAT

    // === INFORMACIÓN BÁSICA ===
    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "descripcion_corta", length = 500)
    private String descripcionCorta;

    // === DIMENSIONES Y PESO ===
    @Column(name = "peso", precision = 10, scale = 2)
    private BigDecimal peso;

    @Column(name = "volumen", precision = 10, scale = 2)
    private BigDecimal volumen;

    @Column(name = "largo", precision = 10, scale = 2)
    private BigDecimal largo;

    @Column(name = "ancho", precision = 10, scale = 2)
    private BigDecimal ancho;

    @Column(name = "alto", precision = 10, scale = 2)
    private BigDecimal alto;

    // === UNIDADES DE MEDIDA ===
    @Column(name = "unidad_compra_id")
    private Long unidadCompraId;

    @Column(name = "unidad_venta_id")
    private Long unidadVentaId;

    @Column(name = "unidad_stock_id")
    private Long unidadStockId;

    // === CLASIFICACIÓN Y CONTROL ===
    @Column(name = "tipo_producto", length = 20)
    private String tipoProducto; // BIEN, SERVICIO

    @Column(name = "maneja_stock", nullable = false)
    private Boolean manejaStock = true;

    @Column(name = "maneja_lotes", nullable = false)
    private Boolean manejaLotes = false;

    @Column(name = "maneja_series", nullable = false)
    private Boolean manejaSeries = false;

    // === NIVELES DE STOCK ===
    @Column(name = "stock_minimo", precision = 10, scale = 2)
    private BigDecimal stockMinimo;

    @Column(name = "stock_maximo", precision = 10, scale = 2)
    private BigDecimal stockMaximo;

    @Column(name = "punto_reorden", precision = 10, scale = 2)
    private BigDecimal puntoReorden;

    // === COSTOS Y PRECIOS ===
    @Column(name = "costo_promedio", precision = 10, scale = 2)
    private BigDecimal costoPromedio;

    @Column(name = "metodo_costeo", length = 20)
    private String metodoCosteo; // PROMEDIO, FIFO, LIFO

    @Column(name = "precio_venta", precision = 10, scale = 2)
    private BigDecimal precioVenta;

    @Column(name = "moneda_codigo", length = 3)
    private String monedaCodigo; // PEN, USD

    // === CONFIGURACIÓN ===
    @Column(name = "estado", length = 20, nullable = false)
    private String estado = "ACTIVO"; // ACTIVO, INACTIVO, DISCONTINUADO

    @Column(name = "permitir_decimales", nullable = false)
    private Boolean permitirDecimales = false;

    @Column(name = "dias_vencimiento")
    private Integer diasVencimiento;

    // === IMPUESTOS (SUNAT) ===
    @Column(name = "afecto_igv", nullable = false)
    private Boolean afectoIgv = true;

    @Column(name = "tipo_afectacion_igv", length = 3)
    private String tipoAfectacionIgv; // 10=Gravado, 20=Exonerado, etc.

    // === AUDITORÍA ===
    @Column(name = "usuario_creacion_id")
    private Long usuarioCreacionId;

    @Column(name = "usuario_actualizacion_id")
    private Long usuarioActualizacionId;

    @CreatedDate
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @LastModifiedDate
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // ===== MÉTODOS DE COMPATIBILIDAD CON CÓDIGO LEGACY =====
    
    /**
     * Alias para SKU (usado en DTOs y Service)
     */
    public String getCodigo() {
        return this.sku;
    }
    
    public void setCodigo(String codigo) {
        this.sku = codigo;
    }
    
    /**
     * Alias para manejaLotes (usado en DTOs)
     */
    public Boolean getControlLote() {
        return this.manejaLotes;
    }
    
    public void setControlLote(Boolean controlLote) {
        this.manejaLotes = controlLote;
    }
    
    /**
     * Alias para manejaSeries (usado en DTOs)
     */
    public Boolean getControlSerie() {
        return this.manejaSeries;
    }
    
    public void setControlSerie(Boolean controlSerie) {
        this.manejaSeries = controlSerie;
    }
    
    /**
     * Alias para permitirDecimales (usado en DTOs)
     */
    public Boolean getPermiteDecimales() {
        return this.permitirDecimales;
    }
    
    public void setPermiteDecimales(Boolean permiteDecimales) {
        this.permitirDecimales = permiteDecimales;
    }
    
    /**
     * Compatibilidad con DTOs legacy - unidadMedidaId mapea a unidad_venta_id
     */
    public Long getUnidadMedidaId() {
        return this.unidadVentaId;
    }
    
    public void setUnidadMedidaId(Long unidadMedidaId) {
        this.unidadVentaId = unidadMedidaId;
    }
    
    /**
     * Compatibilidad con DTOs legacy - monedaId no existe, usar monedaCodigo
     * Por ahora retornamos null para evitar errores
     */
    @Transient
    public Long getMonedaId() {
        // TODO: Mapear monedaCodigo a ID si es necesario
        return null;
    }
    
    public void setMonedaId(Long monedaId) {
        // TODO: Mapear ID a monedaCodigo si es necesario
        // Por ahora usamos PEN por defecto
        if (monedaId != null) {
            this.monedaCodigo = (monedaId == 1) ? "PEN" : "USD";
        }
    }
    
    /**
     * Compatibilidad con DTOs legacy - precioCompra no existe en SQL actual
     */
    @Transient
    public BigDecimal getPrecioCompra() {
        return this.costoPromedio; // Usar costo_promedio como aproximación
    }
    
    public void setPrecioCompra(BigDecimal precioCompra) {
        // Guardar en costo_promedio
        this.costoPromedio = precioCompra;
    }
    
    /**
     * imagenUrl no existe en SQL actual - campo transient
     */
    @Transient
    private String imagenUrl;
    
    public String getImagenUrl() {
        return imagenUrl;
    }
    
    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
}
