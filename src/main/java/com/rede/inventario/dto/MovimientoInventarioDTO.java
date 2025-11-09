package com.rede.inventario.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rede.inventario.entity.MovimientoInventario.TipoMovimiento;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para respuestas de MovimientoInventario
 * 
 * @author Rede ERP
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoInventarioDTO {
    
    private Long idMovimiento;
    private Long empresaId;
    private TipoMovimiento tipoMovimiento;
    private String tipoMovimientoDescripcion;
    
    private Long almacenOrigenId;
    private String almacenOrigenNombre;
    
    private Long almacenDestinoId;
    private String almacenDestinoNombre;
    
    private Long productoId;
    private String productoSku;
    private String productoNombre;
    
    private BigDecimal cantidad;
    private BigDecimal costoUnitario;
    private BigDecimal costoTotal;
    
    private BigDecimal stockAnterior;
    private BigDecimal stockActual;
    
    private String motivo;
    private String documentoReferencia;
    private String tipoDocumentoReferencia;
    
    private Long loteId;
    private String loteNumero;
    
    private Long serieId;
    private String serieNumero;
    
    private Long usuarioId;
    private String usuarioNombre;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fechaMovimiento;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fechaCreacion;
    
    private String observaciones;
    
    private Boolean anulado;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fechaAnulacion;
    
    private String motivoAnulacion;
    private Long usuarioAnulacionId;
    private String usuarioAnulacionNombre;
}
