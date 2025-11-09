package com.rede.inventario.controller;

import com.rede.inventario.dto.UnidadMedidaDTO;
import com.rede.inventario.service.UnidadMedidaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para Unidades de Medida SUNAT
 */
@RestController
@RequestMapping("/unidades-medida")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Unidades de Medida", description = "API para gestión de catálogo SUNAT de unidades de medida")
public class UnidadMedidaController {

    private final UnidadMedidaService unidadMedidaService;

    /**
     * Lista todas las unidades de medida activas
     */
    @GetMapping
    @Operation(summary = "Listar todas las unidades de medida activas", 
               description = "Obtiene el catálogo de unidades de medida SUNAT de la empresa")
    public ResponseEntity<List<UnidadMedidaDTO>> listarUnidades(
            @Parameter(description = "ID de la empresa", required = true)
            @RequestHeader("X-Empresa-ID") Long empresaId) {
        log.info("GET /unidades-medida - Empresa: {}", empresaId);
        return ResponseEntity.ok(unidadMedidaService.listarUnidades(empresaId));
    }

    /**
     * Obtiene una unidad de medida por ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener unidad de medida por ID", 
               description = "Obtiene los detalles de una unidad de medida específica")
    public ResponseEntity<UnidadMedidaDTO> obtenerUnidad(
            @Parameter(description = "ID de la unidad de medida", required = true)
            @PathVariable Long id,
            @Parameter(description = "ID de la empresa", required = true)
            @RequestHeader("X-Empresa-ID") Long empresaId) {
        log.info("GET /unidades-medida/{} - Empresa: {}", id, empresaId);
        return ResponseEntity.ok(unidadMedidaService.obtenerUnidad(id, empresaId));
    }

    /**
     * Busca unidades de medida por nombre
     */
    @GetMapping("/buscar")
    @Operation(summary = "Buscar unidades de medida", 
               description = "Busca unidades de medida por nombre (búsqueda parcial)")
    public ResponseEntity<List<UnidadMedidaDTO>> buscarUnidades(
            @Parameter(description = "Término de búsqueda", required = true)
            @RequestParam String termino,
            @Parameter(description = "ID de la empresa", required = true)
            @RequestHeader("X-Empresa-ID") Long empresaId) {
        log.info("GET /unidades-medida/buscar?termino={} - Empresa: {}", termino, empresaId);
        return ResponseEntity.ok(unidadMedidaService.buscarUnidades(termino, empresaId));
    }

    /**
     * Lista unidades de medida por tipo
     */
    @GetMapping("/tipo/{tipo}")
    @Operation(summary = "Listar unidades por tipo", 
               description = "Obtiene las unidades de medida filtradas por tipo")
    public ResponseEntity<List<UnidadMedidaDTO>> listarPorTipo(
            @Parameter(description = "Tipo de unidad (ej: PESO, LONGITUD, VOLUMEN)", required = true)
            @PathVariable String tipo,
            @Parameter(description = "ID de la empresa", required = true)
            @RequestHeader("X-Empresa-ID") Long empresaId) {
        log.info("GET /unidades-medida/tipo/{} - Empresa: {}", tipo, empresaId);
        return ResponseEntity.ok(unidadMedidaService.listarPorTipo(tipo, empresaId));
    }
}
