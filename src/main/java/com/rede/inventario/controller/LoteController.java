package com.rede.inventario.controller;

import com.rede.inventario.entity.Lote;
import com.rede.inventario.service.LoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/lotes")
public class LoteController {
    @Autowired
    private LoteService loteService;

    @GetMapping
    public List<Lote> getAllLotes() {
        return loteService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lote> getLoteById(@PathVariable Long id) {
        Optional<Lote> lote = loteService.findById(id);
        return lote.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public Lote createLote(@RequestBody Lote lote) {
        return loteService.save(lote);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Lote> updateLote(@PathVariable Long id, @RequestBody Lote loteDetails) {
        Optional<Lote> loteOptional = loteService.findById(id);
        if (!loteOptional.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        Lote lote = loteOptional.get();
        // TODO: Set fields to update here
        // Example: lote.setNombre(loteDetails.getNombre());
        return ResponseEntity.ok(loteService.save(lote));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLote(@PathVariable Long id) {
        if (!loteService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        loteService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
