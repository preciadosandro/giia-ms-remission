package com.project_giia.remisiones_service.events;

import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class RemisionEventPublisher {

    private final ReactiveRedisTemplate<String, String> redisTemplate;

    public RemisionEventPublisher(ReactiveRedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Mono<Long> publishRemisionEvent(String channel, String value) {
        return redisTemplate.convertAndSend(channel, value)
                .doOnNext(count -> System.out.println(" Evento publicado en Redis channel: " + channel));
    }
}
