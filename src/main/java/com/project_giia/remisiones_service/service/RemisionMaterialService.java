package com.project_giia.remisiones_service.service;

import com.project_giia.remisiones_service.clients.DataManagementClient;
import com.project_giia.remisiones_service.entity.RemisionMaterial;
import com.project_giia.remisiones_service.events.RemisionEventPublisher;
import com.project_giia.remisiones_service.repository.RemisionRepository;
import com.project_giia.remisiones_service.repository.RemisionMaterialRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class RemisionMaterialService {

	private final RemisionRepository remisionRepository;
	private final RemisionMaterialRepository remisionMaterialRepository;
    private final RemisionEventPublisher eventPublisher;
    private final DataManagementClient dataManagementClient;
    private final ReactiveRedisTemplate<String, RemisionMaterial> redisTemplate;

    @Value("${datacache.redis.key-prefix.remision-material}")
    private String keyPrefix;

    @Value("${datacache.redis.channel.remision-material}")
    private String channel;

    public RemisionMaterialService(RemisionMaterialRepository materialRepository,
                                   RemisionEventPublisher eventPublisher,
                                   DataManagementClient dataManagementClient,
                                   ReactiveRedisTemplate<String, RemisionMaterial> redisTemplate, RemisionRepository remisionRepository, RemisionMaterialRepository remisionMaterialRepository) {
        this.remisionRepository = remisionRepository;
		this.remisionMaterialRepository = remisionMaterialRepository;
        this.eventPublisher = eventPublisher;
        this.dataManagementClient = dataManagementClient;
        this.redisTemplate = redisTemplate;
    }

    /**
     * Agregar material a una remisión
     */
    public Mono<RemisionMaterial> agregar(RemisionMaterial material) {
        return remisionMaterialRepository.save(material)
                .flatMap(saved ->
                        eventPublisher.publishRemisionEvent(channel, "MATERIAL_ADDED")
                                .thenReturn(saved)
                )
                .doOnError(e -> System.err.println("Error agregando material: " + e.getMessage()));
    }

    /**
     * Listar materiales por ID de remisión
     */
    public Flux<RemisionMaterial> listarPorRemision(Long remisionId) {
        return remisionMaterialRepository.findByRemisionId(remisionId);
    }

    /**
     * Obtener un material por ID
     */
    public Mono<RemisionMaterial> obtener(Long id) {
        String redisKey = keyPrefix + id;
        return redisTemplate.opsForValue()
                .get(redisKey)
                .cast(RemisionMaterial.class);
    }

    /**
     * Actualizar un material de remisión
     */
    public Mono<RemisionMaterial> actualizar(Long id, RemisionMaterial datos) {
        return remisionMaterialRepository.findById(id)
                .flatMap(m -> {
                    m.setCantidad(datos.getCantidad());
                    m.setMaterialId(datos.getMaterialId());
                    return remisionMaterialRepository.save(m).flatMap(saved ->
                                    eventPublisher.publishRemisionEvent(channel, "MATERIAL_UPDATED")
                                            .thenReturn(saved))
                            .doOnError(e -> System.err.println("Error actualizando material: " + e.getMessage()));
                });
    }
    
    /**
     * Agregar un material de remisión
     */
    public Mono<RemisionMaterial> agregarMaterial(RemisionMaterial material) {
        return remisionRepository.findById(material.getId()) // Validar que la remisión exista
            .switchIfEmpty(Mono.error(new RuntimeException("Remisión no encontrada con ID: " + material.getId())))
            .flatMap(remision -> {
                RemisionMaterial nuevo = new RemisionMaterial();
                nuevo.setRemisionId(material.getId()); // Asignar como remision_id
                nuevo.setMaterialId(material.getMaterialId());
                nuevo.setCantidad(material.getCantidad());

                return remisionMaterialRepository.save(nuevo)
                    .flatMap(saved -> eventPublisher.publishRemisionEvent(channel, "MATERIAL_ADDED")
                        .thenReturn(saved))
                    .doOnError(e -> System.err.println("Error agregando material: " + e.getMessage()));
            });
    }

    /**
     * Eliminar (desvincular) un material de la remisión
     */
    
    public Mono<Long> eliminar(Long id) {
        return remisionMaterialRepository.findById(id)
            .flatMap(m -> Mono.defer(() ->
            remisionMaterialRepository.delete(m)
                    .then(eventPublisher.publishRemisionEvent(channel, "MATERIAL_REMOVED"))
            ))
            .doOnError(e -> System.err.println("Error eliminando material: " + e.getMessage()));
    }
}

