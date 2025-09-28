package com.project_giia.remisiones_service.events;

import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
public class RemisionEventPublisher {

    private final ReactiveRedisTemplate<String, Object> redisTemplate;

    public RemisionEventPublisher(ReactiveRedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Publicar evento genérico de remisión
     * @param channel canal en Redis (ej: "remisiones:created")
     * @param value tipo de evento (ej: "REMISION_CREATED")
     */
    public Mono<Long> publishRemisionEvent(String channel, String value) {
        Map<String, String> eventMessage = Map.of("type", value);
        return redisTemplate.convertAndSend(channel, eventMessage)
                .doOnNext(count ->
                        System.out.println("Evento de remisión publicado en Redis: " + channel + " => " + value)
                );
    }
}
