package com.project_giia.remisiones_service.controller;

import com.project_giia.remisiones_service.entity.Remision;
import com.project_giia.remisiones_service.service.RemisionService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/remisiones")
public class RemisionController {

    private final RemisionService remisionService;

    public RemisionController(RemisionService remisionService) {
        this.remisionService = remisionService;
    }

    /**
     * POST /api/remisiones
     */
    @PostMapping
    public Mono<Remision> crear(@RequestBody Remision remision) {
        return remisionService.crear(remision);
    }

    /**
     * GET /api/remisiones
     */
    @GetMapping
    public Flux<Remision> listar() {
        return remisionService.listar();
    }

    /**
     * GET /api/remisiones/{id}
     */
    @GetMapping("/{id}")
    public Mono<Remision> obtener(@PathVariable Long id) {
        return remisionService.obtener(id);
    }

    /**
     * PUT /api/remisiones/{id}/estado
     */
    @PutMapping("/{id}/estado")
    public Mono<Remision> actualizarEstado(@PathVariable Long id,
                                           @RequestParam Long estado) {
        return remisionService.actualizarEstado(id, estado);
    }

    /**
     * GET /api/remisiones/proveedor/{proveedorId}
     */
    @GetMapping("/proveedor/{proveedorId}")
    public Flux<Remision> listarPorProveedor(@PathVariable Long proveedorId) {
        return remisionService.listarPorProveedor(proveedorId);
    }

    /**
     * POST /api/remisiones/{id}/qr
     */
    @GetMapping("/qr/{id}")
    public Mono<ResponseEntity<ByteArrayResource>> descargarQr(@PathVariable Long id) {
        return remisionService.generarQr(id);
    }
}
