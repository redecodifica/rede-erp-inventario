package com.rede.inventario.controller;

import com.rede.inventario.dto.AlmacenDTO;
import com.rede.inventario.dto.AlmacenRequest;
import com.rede.inventario.service.AlmacenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller: Gestión de Almacenes
 */
@RestController
@RequestMapping("/almacenes")
@RequiredArgsConstructor
@Tag(name = "Almacenes", description = "API de gestión de almacenes")
@SecurityRequirement(name = "Bearer JWT")
public class AlmacenController {

    private final AlmacenService almacenService;

    @GetMapping
    @Operation(summary = "Listar almacenes", description = "Obtiene todos los almacenes activos de la empresa")
    public ResponseEntity<List<AlmacenDTO>> listarAlmacenes() {
        return ResponseEntity.ok(almacenService.listarAlmacenes());
    }

    @GetMapping("/establecimiento/{establecimientoId}")
    @Operation(summary = "Almacenes por establecimiento", 
               description = "Obtiene almacenes de un establecimiento específico")
    public ResponseEntity<List<AlmacenDTO>> listarPorEstablecimiento(
            @PathVariable Long establecimientoId) {
        return ResponseEntity.ok(almacenService.listarPorEstablecimiento(establecimientoId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener almacén", description = "Obtiene un almacén por su ID")
    public ResponseEntity<AlmacenDTO> obtenerAlmacen(@PathVariable Long id) {
        return ResponseEntity.ok(almacenService.obtenerPorId(id));
    }

    @GetMapping("/principal")
    @Operation(summary = "Obtener almacén principal", 
               description = "Obtiene el almacén marcado como principal")
    public ResponseEntity<AlmacenDTO> obtenerAlmacenPrincipal() {
        return ResponseEntity.ok(almacenService.obtenerAlmacenPrincipal());
    }

    @PostMapping
    @Operation(summary = "Crear almacén", description = "Crea un nuevo almacén")
    public ResponseEntity<AlmacenDTO> crearAlmacen(@Valid @RequestBody AlmacenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(almacenService.crearAlmacen(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar almacén", description = "Actualiza un almacén existente")
    public ResponseEntity<AlmacenDTO> actualizarAlmacen(
            @PathVariable Long id,
            @Valid @RequestBody AlmacenRequest request) {
        return ResponseEntity.ok(almacenService.actualizarAlmacen(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar almacén", description = "Desactiva un almacén (soft delete)")
    public ResponseEntity<Void> eliminarAlmacen(@PathVariable Long id) {
        almacenService.eliminarAlmacen(id);
        return ResponseEntity.noContent().build();
    }
}
