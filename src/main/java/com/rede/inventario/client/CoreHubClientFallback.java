package com.rede.inventario.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * Fallback para CoreHubClient cuando el servicio no está disponible
 */
@Component
@Slf4j
public class CoreHubClientFallback implements CoreHubClient {

    @Override
    public ResponseEntity<ConfiguracionEmpresaDTO> obtenerConfiguracion(String token, Long empresaId) {
        log.warn("CoreHub Service no disponible - Usando fallback para configuración empresa {}", empresaId);
        return ResponseEntity.ok(new ConfiguracionEmpresaDTO(
            empresaId,
            java.math.BigDecimal.valueOf(3.80),
            java.math.BigDecimal.valueOf(3.75)
        ));
    }

    @Override
    public ResponseEntity<TipoCambioDTO> obtenerTipoCambioVigente(String token) {
        log.warn("CoreHub Service no disponible - Usando fallback para tipo cambio");
        return ResponseEntity.ok(new TipoCambioDTO(
            java.time.LocalDate.now(),
            java.math.BigDecimal.valueOf(3.75),
            java.math.BigDecimal.valueOf(3.80)
        ));
    }

    @Override
    public ResponseEntity<MonedaDTO> obtenerMoneda(String token, Long id) {
        log.warn("CoreHub Service no disponible - Usando fallback para moneda {}", id);
        return ResponseEntity.ok(new MonedaDTO(
            id,
            "PEN",
            "Soles",
            "S/"
        ));
    }
}
