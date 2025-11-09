package com.rede.inventario.controller;

import com.rede.inventario.dto.CategoriaProductoDTO;
import com.rede.inventario.dto.CategoriaProductoRequest;
import com.rede.inventario.service.CategoriaProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
@RequiredArgsConstructor
@Slf4j
public class CategoriaProductoController {

    private final CategoriaProductoService categoriaService;

    /**
     * Lista todas las categorías activas
     * GET /api/inventario/categorias
     */
    @GetMapping
    public ResponseEntity<List<CategoriaProductoDTO>> listarCategorias(
            @RequestHeader("X-Empresa-ID") Long empresaId,
            @RequestParam(required = false) Long padreId,
            @RequestParam(required = false) String buscar) {
        
        log.info("GET /categorias - empresaId: {}, padreId: {}, buscar: {}", empresaId, padreId, buscar);

        List<CategoriaProductoDTO> categorias;
        
        if (buscar != null && !buscar.isEmpty()) {
            categorias = categoriaService.buscarCategorias(empresaId, buscar);
        } else if (padreId != null) {
            categorias = categoriaService.listarSubcategorias(empresaId, padreId);
        } else if (padreId == null && buscar == null) {
            // Si no hay filtros, devuelve todas
            categorias = categoriaService.listarCategorias(empresaId);
        } else {
            categorias = categoriaService.listarCategorias(empresaId);
        }

        return ResponseEntity.ok(categorias);
    }

    /**
     * Lista categorías raíz (nivel superior)
     * GET /api/inventario/categorias/raiz
     */
    @GetMapping("/raiz")
    public ResponseEntity<List<CategoriaProductoDTO>> listarCategoriasRaiz(
            @RequestHeader("X-Empresa-ID") Long empresaId) {
        
        log.info("GET /categorias/raiz - empresaId: {}", empresaId);
        List<CategoriaProductoDTO> categorias = categoriaService.listarCategoriasRaiz(empresaId);
        return ResponseEntity.ok(categorias);
    }

    /**
     * Obtiene una categoría por ID
     * GET /api/inventario/categorias/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaProductoDTO> obtenerCategoria(
            @PathVariable Long id,
            @RequestHeader("X-Empresa-ID") Long empresaId) {
        
        log.info("GET /categorias/{} - empresaId: {}", id, empresaId);
        CategoriaProductoDTO categoria = categoriaService.obtenerCategoria(id, empresaId);
        return ResponseEntity.ok(categoria);
    }

    /**
     * Crea una nueva categoría
     * POST /api/inventario/categorias
     */
    @PostMapping
    public ResponseEntity<CategoriaProductoDTO> crearCategoria(
            @Valid @RequestBody CategoriaProductoRequest request,
            @RequestHeader("X-Empresa-ID") Long empresaId) {
        
        log.info("POST /categorias - empresaId: {}, nombre: {}", empresaId, request.getNombre());
        CategoriaProductoDTO categoria = categoriaService.crearCategoria(request, empresaId);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoria);
    }

    /**
     * Actualiza una categoría existente
     * PUT /api/inventario/categorias/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaProductoDTO> actualizarCategoria(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaProductoRequest request,
            @RequestHeader("X-Empresa-ID") Long empresaId) {
        
        log.info("PUT /categorias/{} - empresaId: {}, nombre: {}", id, empresaId, request.getNombre());
        CategoriaProductoDTO categoria = categoriaService.actualizarCategoria(id, request, empresaId);
        return ResponseEntity.ok(categoria);
    }

    /**
     * Elimina (desactiva) una categoría
     * DELETE /api/inventario/categorias/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(
            @PathVariable Long id,
            @RequestHeader("X-Empresa-ID") Long empresaId) {
        
        log.info("DELETE /categorias/{} - empresaId: {}", id, empresaId);
        categoriaService.eliminarCategoria(id, empresaId);
        return ResponseEntity.noContent().build();
    }
}
