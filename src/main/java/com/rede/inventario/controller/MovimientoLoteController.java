package com.rede.inventario.controller;

import com.rede.inventario.entity.MovimientoLote;
import com.rede.inventario.service.MovimientoLoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/movimientos-lote")
public class MovimientoLoteController {
    @Autowired
    private MovimientoLoteService movimientoLoteService;

    @GetMapping
    public List<MovimientoLote> getAllMovimientosLote() {
        return movimientoLoteService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoLote> getMovimientoLoteById(@PathVariable Long id) {
        Optional<MovimientoLote> movimientoLote = movimientoLoteService.findById(id);
        return movimientoLote.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public MovimientoLote createMovimientoLote(@RequestBody MovimientoLote movimientoLote) {
        return movimientoLoteService.save(movimientoLote);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoLote> updateMovimientoLote(@PathVariable Long id, @RequestBody MovimientoLote movimientoLoteDetails) {
        Optional<MovimientoLote> movimientoLoteOptional = movimientoLoteService.findById(id);
        if (!movimientoLoteOptional.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        MovimientoLote movimientoLote = movimientoLoteOptional.get();
        // TODO: Set fields to update here
        // Example: movimientoLote.setCantidad(movimientoLoteDetails.getCantidad());
        return ResponseEntity.ok(movimientoLoteService.save(movimientoLote));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovimientoLote(@PathVariable Long id) {
        if (!movimientoLoteService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        movimientoLoteService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
