package com.rede.inventario.controller;

import com.rede.inventario.dto.*;
import com.rede.inventario.entity.Conteo;
import com.rede.inventario.entity.ConteoAjuste;
import com.rede.inventario.entity.ConteoDetalle;
import com.rede.inventario.service.ConteoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/conteos")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ConteoController {

    private final ConteoService conteoService;

    // ========== LISTADOS ==========

    @GetMapping("/empresa/{empresaId}")
    public ResponseEntity<List<Conteo>> listarPorEmpresa(@PathVariable Long empresaId) {
        log.info("GET /conteos/empresa/{}", empresaId);
        List<Conteo> conteos = conteoService.listarPorEmpresa(empresaId);
        return ResponseEntity.ok(conteos);
    }

    @GetMapping("/empresa/{empresaId}/estado/{estado}")
    public ResponseEntity<List<Conteo>> listarPorEmpresaYEstado(
            @PathVariable Long empresaId,
            @PathVariable Conteo.EstadoConteo estado) {
        log.info("GET /conteos/empresa/{}/estado/{}", empresaId, estado);
        List<Conteo> conteos = conteoService.listarPorEmpresaYEstado(empresaId, estado);
        return ResponseEntity.ok(conteos);
    }

    @GetMapping("/empresa/{empresaId}/almacen/{almacenId}")
    public ResponseEntity<List<Conteo>> listarPorEmpresaYAlmacen(
            @PathVariable Long empresaId,
            @PathVariable Long almacenId) {
        log.info("GET /conteos/empresa/{}/almacen/{}", empresaId, almacenId);
        List<Conteo> conteos = conteoService.listarPorEmpresaYAlmacen(empresaId, almacenId);
        return ResponseEntity.ok(conteos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Conteo> obtenerPorId(@PathVariable Long id) {
        log.info("GET /conteos/{}", id);
        Conteo conteo = conteoService.obtenerPorId(id);
        return ResponseEntity.ok(conteo);
    }

    // ========== CREACIÓN ==========

    @PostMapping
    public ResponseEntity<Conteo> crear(@RequestBody Conteo conteo) {
        log.info("POST /api/conteos - Tipo: {}, Almacén: {}", conteo.getTipoConteo(), conteo.getAlmacenId());
        try {
            Conteo nuevoConteo = conteoService.crearConteo(conteo);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevoConteo);
        } catch (Exception e) {
            log.error("Error creando conteo", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== INICIAR ==========

    @PutMapping("/{id}/iniciar")
    public ResponseEntity<Conteo> iniciar(
            @PathVariable Long id,
            @RequestParam Long usuarioId) {
        log.info("PUT /conteos/{}/iniciar - Usuario: {}", id, usuarioId);
        try {
            Conteo conteo = conteoService.iniciarConteo(id, usuarioId);
            return ResponseEntity.ok(conteo);
        } catch (Exception e) {
            log.error("Error iniciando conteo", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    // ========== REGISTRAR CONTEO ==========

    @PutMapping("/detalle/registrar")
    public ResponseEntity<ConteoDetalle> registrarConteo(
            @RequestBody RegistrarConteoRequest request,
            @RequestParam Long usuarioId) {
        log.info("PUT /conteos/detalle/registrar - Detalle: {}, Cantidad: {}", 
                request.getIdDetalle(), request.getCantidadContada());
        try {
            ConteoDetalle detalle = conteoService.registrarConteo(
                    request.getIdDetalle(), 
                    request.getCantidadContada(), 
                    usuarioId);
            
            if (request.getObservaciones() != null) {
                detalle.setObservaciones(request.getObservaciones());
            }
            
            return ResponseEntity.ok(detalle);
        } catch (Exception e) {
            log.error("Error registrando conteo", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    // ========== FINALIZAR ==========

    @PutMapping("/{id}/finalizar")
    public ResponseEntity<Conteo> finalizar(@PathVariable Long id) {
        log.info("PUT /conteos/{}/finalizar", id);
        try {
            Conteo conteo = conteoService.finalizarConteo(id);
            return ResponseEntity.ok(conteo);
        } catch (Exception e) {
            log.error("Error finalizando conteo: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    // ========== APROBAR ==========

    @PutMapping("/aprobar")
    public ResponseEntity<Conteo> aprobar(
            @RequestBody AprobarConteoRequest request,
            @RequestParam Long usuarioAprobadorId) {
        log.info("PUT /conteos/aprobar - Conteo: {}, Usuario: {}", 
                request.getIdConteo(), usuarioAprobadorId);
        try {
            Conteo conteo = conteoService.aprobarConteo(request.getIdConteo(), usuarioAprobadorId);
            return ResponseEntity.ok(conteo);
        } catch (Exception e) {
            log.error("Error aprobando conteo: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    // ========== RECHAZAR ==========

    @PutMapping("/rechazar")
    public ResponseEntity<Conteo> rechazar(
            @RequestBody RechazarConteoRequest request,
            @RequestParam Long usuarioAprobadorId) {
        log.info("PUT /conteos/rechazar - Conteo: {}, Motivo: {}", 
                request.getIdConteo(), request.getMotivoRechazo());
        try {
            Conteo conteo = conteoService.rechazarConteo(
                    request.getIdConteo(), 
                    request.getMotivoRechazo(), 
                    usuarioAprobadorId);
            return ResponseEntity.ok(conteo);
        } catch (Exception e) {
            log.error("Error rechazando conteo: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    // ========== CONSULTAS ==========

    @GetMapping("/{id}/detalles")
    public ResponseEntity<List<ConteoDetalle>> obtenerDetalles(@PathVariable Long id) {
        log.info("GET /conteos/{}/detalles", id);
        List<ConteoDetalle> detalles = conteoService.obtenerDetalles(id);
        return ResponseEntity.ok(detalles);
    }

    @GetMapping("/{id}/diferencias")
    public ResponseEntity<List<ConteoDetalle>> obtenerDiferencias(@PathVariable Long id) {
        log.info("GET /conteos/{}/diferencias", id);
        List<ConteoDetalle> diferencias = conteoService.obtenerDetallesConDiferencias(id);
        return ResponseEntity.ok(diferencias);
    }

    @GetMapping("/{id}/ajustes")
    public ResponseEntity<List<ConteoAjuste>> obtenerAjustes(@PathVariable Long id) {
        log.info("GET /conteos/{}/ajustes", id);
        List<ConteoAjuste> ajustes = conteoService.obtenerAjustes(id);
        return ResponseEntity.ok(ajustes);
    }

    @GetMapping("/{id}/pendientes")
    public ResponseEntity<Long> contarPendientes(@PathVariable Long id) {
        log.info("GET /conteos/{}/pendientes", id);
        Long pendientes = conteoService.contarPendientes(id);
        return ResponseEntity.ok(pendientes);
    }
}
