package com.rede.inventario.controller;

import com.rede.inventario.dto.AsignarCategoriasRequest;
import com.rede.inventario.dto.ProductoCategoriaDTO;
import com.rede.inventario.service.ProductoCategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productos")
@RequiredArgsConstructor
@Tag(name = "Producto-Categorías", description = "Gestión de categorías de productos")
public class ProductoCategoriaController {

    private final ProductoCategoriaService productoCategoriaService;

    /**
     * Obtiene todas las categorías de un producto
     */
    @GetMapping("/{productoId}/categorias")
    @Operation(summary = "Listar categorías de un producto")
    public ResponseEntity<List<ProductoCategoriaDTO>> obtenerCategorias(
            @PathVariable Long productoId) {
        List<ProductoCategoriaDTO> categorias = productoCategoriaService.obtenerCategoriasPorProducto(productoId);
        return ResponseEntity.ok(categorias);
    }

    /**
     * Asigna múltiples categorías a un producto (reemplaza las existentes)
     */
    @PostMapping("/{productoId}/categorias")
    @Operation(summary = "Asignar categorías a un producto")
    public ResponseEntity<List<ProductoCategoriaDTO>> asignarCategorias(
            @PathVariable Long productoId,
            @RequestBody AsignarCategoriasRequest request) {
        
        if (request.getCategoriasIds() == null || request.getCategoriasIds().isEmpty()) {
            // Si no hay categorías, eliminar todas
            productoCategoriaService.eliminarTodasLasCategorias(productoId);
            return ResponseEntity.ok(List.of());
        }

        List<ProductoCategoriaDTO> categorias = productoCategoriaService.asignarCategorias(
                productoId, 
                request.getCategoriasIds()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(categorias);
    }

    /**
     * Asigna una categoría individual a un producto
     */
    @PostMapping("/{productoId}/categorias/{categoriaId}")
    @Operation(summary = "Asignar una categoría a un producto")
    public ResponseEntity<ProductoCategoriaDTO> asignarCategoria(
            @PathVariable Long productoId,
            @PathVariable Long categoriaId,
            @RequestParam(required = false, defaultValue = "false") Boolean esPrincipal) {
        
        ProductoCategoriaDTO categoria = productoCategoriaService.asignarCategoria(
                productoId, 
                categoriaId, 
                esPrincipal
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(categoria);
    }

    /**
     * Marca una categoría como principal
     */
    @PutMapping("/{productoId}/categorias/{categoriaId}/principal")
    @Operation(summary = "Marcar categoría como principal")
    public ResponseEntity<ProductoCategoriaDTO> marcarComoPrincipal(
            @PathVariable Long productoId,
            @PathVariable Long categoriaId) {
        
        ProductoCategoriaDTO categoria = productoCategoriaService.marcarComoPrincipal(
                productoId, 
                categoriaId
        );
        return ResponseEntity.ok(categoria);
    }

    /**
     * Elimina una categoría de un producto
     */
    @DeleteMapping("/{productoId}/categorias/{categoriaId}")
    @Operation(summary = "Eliminar categoría de un producto")
    public ResponseEntity<Void> eliminarCategoria(
            @PathVariable Long productoId,
            @PathVariable Long categoriaId) {
        
        productoCategoriaService.eliminarCategoria(productoId, categoriaId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Elimina todas las categorías de un producto
     */
    @DeleteMapping("/{productoId}/categorias")
    @Operation(summary = "Eliminar todas las categorías de un producto")
    public ResponseEntity<Void> eliminarTodasLasCategorias(@PathVariable Long productoId) {
        productoCategoriaService.eliminarTodasLasCategorias(productoId);
        return ResponseEntity.noContent().build();
    }
}
