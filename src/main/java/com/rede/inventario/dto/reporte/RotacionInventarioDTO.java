package com.rede.inventario.dto.reporte;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RotacionInventarioDTO {
    private Long productoId;
    private String productoNombre;
    private String productoSku;
    private BigDecimal costoVentasAnual;
    private BigDecimal valorPromedioInventario;
    private BigDecimal indiceRotacion; // costoVentas / valorPromedio
    private Integer diasPromedioCobro; // 365 / indiceRotacion
    private String clasificacion; // "RAPIDA", "MEDIA", "LENTA"
}
