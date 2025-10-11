package com.project_giia.remisiones_service.service;

import com.project_giia.remisiones_service.clients.DataManagementClient;
import com.project_giia.remisiones_service.entity.Remision;
import com.project_giia.remisiones_service.events.RemisionEventPublisher;
import com.project_giia.remisiones_service.repository.RemisionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;


@Service
public class RemisionService {

    private final RemisionRepository remisionRepository;
    private final RemisionEventPublisher eventPublisher;
    private final DataManagementClient dataManagementClient;
    private final ReactiveRedisTemplate<String, Remision> redisTemplate;

    @Value("${datacache.redis.key-prefix.remision}")
    private String keyPrefix;

    @Value("${datacache.redis.channel.remision}")
    private String channel;

    public RemisionService(RemisionRepository remisionRepository,
                           RemisionEventPublisher eventPublisher,
                           DataManagementClient dataManagementClient,
                           ReactiveRedisTemplate<String, Remision> redisTemplate) {
        this.remisionRepository = remisionRepository;
        this.eventPublisher = eventPublisher;
        this.dataManagementClient = dataManagementClient;
        this.redisTemplate = redisTemplate;
    }

    /**
     * Crear nueva remisión
     */
    public Mono<Remision> crear(Remision remision) {
        return remisionRepository.save(remision)
                .flatMap(saved ->
                        eventPublisher.publishRemisionEvent(channel, "REMISION_CREATED")
                                .thenReturn(saved)
                )
                .doOnError(e -> System.err.println("Error creando remisión: " + e.getMessage()));
    }

    /**
     * Listar todas las remisiones desde Redis (cache)
     */
    public Flux<Remision> listar() {
        return redisTemplate.keys(keyPrefix + "*")
                .flatMap(key -> redisTemplate.opsForValue()
                        .get(key)
                        .cast(Remision.class));
    }

    /**
     * Obtener una remisión por ID desde Redis (cache)
     */
    public Mono<Remision> obtener(Long id) {
        String redisKey = keyPrefix + id;
        return redisTemplate.opsForValue()
                .get(redisKey)
                .cast(Remision.class);
    }

    /**
     * Actualizar remisión completa
     */
    public Mono<Remision> actualizar(Long id, Remision datos) {
        return remisionRepository.findById(id)
                .flatMap(r -> {
                    r.setNumeroRemision(datos.getNumeroRemision());
                    r.setProveedorId(datos.getProveedorId());
                    r.setEstadoId(datos.getEstadoId());
                    return remisionRepository.save(r).flatMap(saved ->
                                    eventPublisher.publishRemisionEvent(channel, "REMISION_UPDATED")
                                            .thenReturn(saved))
                            .doOnError(e -> System.err.println("Error actualizando remisión: " + e.getMessage()));
                });
    }

    /**
     * Actualizar solo el estado de la remisión
     */
    public Mono<Remision> actualizarEstado(Long id, Long estado) {
        return remisionRepository.findById(id)
                .flatMap(r -> {
                    r.setEstadoId(estado);
                    return remisionRepository.save(r).flatMap(saved ->
                                    eventPublisher.publishRemisionEvent(channel, "REMISION_STATE_UPDATED")
                                            .thenReturn(saved))
                            .doOnError(e -> System.err.println("Error actualizando estado: " + e.getMessage()));
                });
    }

    /**
     * Cancelar (desactivar) una remisión
     */
    public Mono<Remision> cancelar(Long id) {
        return remisionRepository.findById(id)
                .flatMap(r -> {
                    r.setEstadoId((long) -1); // -1 = cancelada
                    return remisionRepository.save(r).flatMap(saved ->
                                    eventPublisher.publishRemisionEvent(channel, "REMISION_CANCELLED")
                                            .thenReturn(saved))
                            .doOnError(e -> System.err.println("Error cancelando remisión: " + e.getMessage()));
                });
    }

    /**
     * Listar remisiones por proveedor
     */
    //consulte en cache completo luego filtar por proveedorId
    public Flux<Remision> listarPorProveedor(Long proveedorId) {
        return remisionRepository.findByProveedorId(proveedorId);
    }

    /**
     * Generar código QR para la remisión
     * (simulado como UUID en este ejemplo)
     */

    public Mono<ResponseEntity<ByteArrayResource>> generarQr(Long id) {
        return remisionRepository.findById(id)
                .flatMap(r -> {
                    String qrContent = id.toString();
                    try {
                        QRCodeWriter qrCodeWriter = new QRCodeWriter();
                        BitMatrix bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, 300, 300);

                        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
                        MatrixToImageWriter.writeToStream(bitMatrix, "JPEG", pngOutputStream);
                        byte[] qrBytes = pngOutputStream.toByteArray();

                        ByteArrayResource resource = new ByteArrayResource(qrBytes);

                        return Mono.just(
                                ResponseEntity.ok()
                                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=qr-" + id + ".jpg")
                                        .contentType(MediaType.IMAGE_JPEG)
                                        .contentLength(qrBytes.length)
                                        .body(resource)
                        );
                    } catch (WriterException | IOException e) {
                        return Mono.error(new RuntimeException("Error generando QR: " + e.getMessage()));
                    }
                })
                .doOnError(e -> System.err.println("Error generando QR: " + e.getMessage()));
    }






}
