package com.rede.inventario.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Feign Client para comunicación con CoreHub Service
 * Obtiene información de monedas, tipos de cambio y configuraciones
 */
@FeignClient(
    name = "corehub-service",
    url = "${services.corehub.url}",
    fallback = CoreHubClientFallback.class
)
public interface CoreHubClient {

    /**
     * Obtener configuración de empresa (incluye tipo cambio)
     */
    @GetMapping("/configuraciones-empresa/{empresaId}")
    ResponseEntity<ConfiguracionEmpresaDTO> obtenerConfiguracion(
        @RequestHeader("Authorization") String token,
        @PathVariable Long empresaId
    );

    /**
     * Obtener tipo de cambio vigente
     */
    @GetMapping("/tipos-cambio/vigente")
    ResponseEntity<TipoCambioDTO> obtenerTipoCambioVigente(
        @RequestHeader("Authorization") String token
    );

    /**
     * Obtener información de moneda
     */
    @GetMapping("/monedas/{id}")
    ResponseEntity<MonedaDTO> obtenerMoneda(
        @RequestHeader("Authorization") String token,
        @PathVariable Long id
    );
}

/**
 * DTOs para respuestas de CoreHub
 */
record ConfiguracionEmpresaDTO(
    Long empresaId,
    java.math.BigDecimal tipoCambioVenta,
    java.math.BigDecimal tipoCambioCompra
) {}

record TipoCambioDTO(
    java.time.LocalDate fecha,
    java.math.BigDecimal compra,
    java.math.BigDecimal venta
) {}

record MonedaDTO(
    Long id,
    String codigo,
    String nombre,
    String simbolo
) {}
