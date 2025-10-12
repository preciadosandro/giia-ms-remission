package com.project_giia.remisiones_service.controller;

import com.project_giia.remisiones_service.dtos.RemisionRequest;
import com.project_giia.remisiones_service.entity.Remision;
import com.project_giia.remisiones_service.service.RemisionService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;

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
    public ResponseEntity<Mono<Remision>> crear(@RequestBody RemisionRequest remision) {
        return ResponseEntity.ok(remisionService.crear(remision));
    }

    /**
     * GET /api/remisiones
     */
    @GetMapping
    public ResponseEntity<Flux<Remision>>listar() {

        return ResponseEntity.ok(remisionService.listar());
    }

    /**
     * GET /api/remisiones/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Mono<Remision>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(remisionService.obtener(id));
    }

    /**
     * PUT /api/remisiones/{id}/estado
     */
    @PutMapping("/{id}/estado")
    public ResponseEntity<Mono<Remision>> actualizarEstado(@PathVariable Long id,
                                                           @RequestBody RemisionRequest remisionRequest) {
        return ResponseEntity.ok(remisionService.actualizarEstado(id, remisionRequest));
    }

    /**
     * GET /api/remisiones/proveedor/{proveedorId}
     */
    @GetMapping("/proveedor/{proveedorId}")
    public ResponseEntity<Flux<Remision>> listarPorProveedor(@PathVariable Long proveedorId) {
        return ResponseEntity.ok(remisionService.listarPorProveedor(proveedorId));
    }

    /**
     * POST /api/remisiones/{id}/qr
     */
    @GetMapping("/qr/{id}")
    public Mono<ResponseEntity<ByteArrayResource>> descargarQr(@PathVariable Long id) {
        return remisionService.generarQr(id);
    }

    @PostMapping(value = "/leer", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Mono<Remision>> leerQr(@RequestPart("file") FilePart file) throws IOException {
        return ResponseEntity.ok(remisionService.leerRemision(file));
    }

}
