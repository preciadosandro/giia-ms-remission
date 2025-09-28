package com.project_giia.remisiones_service.repository;

import com.project_giia.remisiones_service.entity.Remision;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface RemisionRepository extends ReactiveCrudRepository<Remision, Long> {
    Flux<Remision> findByProveedorId(Long proveedorId);
}
