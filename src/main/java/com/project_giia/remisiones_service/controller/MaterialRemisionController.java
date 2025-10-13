package com.project_giia.remisiones_service.controller;

import com.project_giia.remisiones_service.entity.RemisionMaterial;
import com.project_giia.remisiones_service.service.RemisionMaterialService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/remisiones/{remisionId}/materiales")
public class MaterialRemisionController {

    private final RemisionMaterialService materialService;

    public MaterialRemisionController(RemisionMaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    public Flux<RemisionMaterial> listar(@PathVariable Long remisionId) {
        return materialService.listarPorRemision(remisionId);
    }

    @PostMapping
    public Mono<RemisionMaterial> agregarMaterial(@PathVariable Long remisionId,
                                                  @RequestBody RemisionMaterial material) {
        material.setRemisionId(remisionId);
        return materialService.agregarMaterial(material);
    }
}
