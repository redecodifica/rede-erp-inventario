package com.rede.inventario.controller;

import com.rede.inventario.dto.MarcaDTO;
import com.rede.inventario.dto.MarcaRequest;
import com.rede.inventario.service.MarcaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller: Gestión de Marcas
 */
@RestController
@RequestMapping("/marcas")
@RequiredArgsConstructor
@Tag(name = "Marcas", description = "API de gestión de marcas de productos")
@SecurityRequirement(name = "Bearer JWT")
public class MarcaController {

    private final MarcaService marcaService;

    @GetMapping
    @Operation(summary = "Listar marcas", description = "Obtiene lista de marcas activas de la empresa")
    public ResponseEntity<List<MarcaDTO>> listarMarcas(
            @RequestHeader(value = "X-Empresa-ID", required = true) Long empresaId) {
        return ResponseEntity.ok(marcaService.listarMarcas(empresaId));
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar marcas paginado", description = "Obtiene lista paginada de marcas")
    public ResponseEntity<Page<MarcaDTO>> listarMarcasPaginado(
            @RequestHeader(value = "X-Empresa-ID", required = true) Long empresaId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(marcaService.listarMarcasPaginado(empresaId, pageable));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar marcas", description = "Busca marcas por nombre")
    public ResponseEntity<List<MarcaDTO>> buscarMarcas(
            @RequestHeader(value = "X-Empresa-ID", required = true) Long empresaId,
            @RequestParam String termino) {
        return ResponseEntity.ok(marcaService.buscarMarcas(empresaId, termino));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener marca", description = "Obtiene una marca por su ID")
    public ResponseEntity<MarcaDTO> obtenerMarca(
            @PathVariable Long id,
            @RequestHeader(value = "X-Empresa-ID", required = true) Long empresaId) {
        return ResponseEntity.ok(marcaService.obtenerMarca(id, empresaId));
    }

    @PostMapping
    @Operation(summary = "Crear marca", description = "Crea una nueva marca")
    public ResponseEntity<MarcaDTO> crearMarca(
            @Valid @RequestBody MarcaRequest request,
            @RequestHeader(value = "X-Empresa-ID", required = true) Long empresaId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(marcaService.crearMarca(request, empresaId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar marca", description = "Actualiza una marca existente")
    public ResponseEntity<MarcaDTO> actualizarMarca(
            @PathVariable Long id,
            @Valid @RequestBody MarcaRequest request,
            @RequestHeader(value = "X-Empresa-ID", required = true) Long empresaId) {
        return ResponseEntity.ok(marcaService.actualizarMarca(id, request, empresaId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar marca", description = "Desactiva una marca (soft delete)")
    public ResponseEntity<Void> eliminarMarca(
            @PathVariable Long id,
            @RequestHeader(value = "X-Empresa-ID", required = true) Long empresaId) {
        marcaService.eliminarMarca(id, empresaId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/reactivar")
    @Operation(summary = "Reactivar marca", description = "Reactiva una marca desactivada")
    public ResponseEntity<MarcaDTO> reactivarMarca(
            @PathVariable Long id,
            @RequestHeader(value = "X-Empresa-ID", required = true) Long empresaId) {
        return ResponseEntity.ok(marcaService.reactivarMarca(id, empresaId));
    }
}
