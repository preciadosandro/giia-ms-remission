package com.project_giia.remisiones_service.repository;

import com.project_giia.remisiones_service.entity.RemisionMaterial;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface RemisionMaterialRepository extends ReactiveCrudRepository<RemisionMaterial, Long> {
    Flux<RemisionMaterial> findByRemisionId(Long remisionId);
}
