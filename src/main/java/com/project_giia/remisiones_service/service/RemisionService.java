package com.project_giia.remisiones_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project_giia.remisiones_service.dtos.RemisionMaterialRequest;
import com.project_giia.remisiones_service.dtos.RemisionRequest;
import com.project_giia.remisiones_service.entity.Remision;
import com.project_giia.remisiones_service.entity.RemisionMaterial;
import com.project_giia.remisiones_service.events.RemisionEventPublisher;
import com.project_giia.remisiones_service.repository.RemisionMaterialRepository;
import com.project_giia.remisiones_service.repository.RemisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import java.io.IOException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;



@Service
@RequiredArgsConstructor
public class RemisionService {

    private final RemisionRepository remisionRepository;
    private final RemisionMaterialRepository remisionMaterialRepository;
    private final RemisionEventPublisher eventPublisher;
    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final RemisionMaterialService remisionMaterialService;

    @Value("${datacache.redis.key-prefix.remision}")
    private String keyPrefix;

    @Value("${datacache.redis.channel.remision}")
    private String channel;



    /**
     * Crear nueva remisión
     */

    public Mono<Remision> crear(RemisionRequest remisionRq) {
        Remision remision = new Remision();
        if(remisionRq.getProveedorId()!=null){
            remision.setProveedorId(remisionRq.getProveedorId());
        }
        remision.setIdUsuario(remisionRq.getUsuarioId());
        remision.setNumeroRemision(generateRandomId());
        remision.setObservaciones(remisionRq.getObservaciones());
        remision.setTipo(remisionRq.getTipo());
        if(remisionRq.getTipo().equals("0")){
            remision.setEstadoId(1L);
        }else{
            remision.setEstadoId(3L);
        }


        return remisionRepository.save(remision)
                .flatMap(saved-> {
                    List<RemisionMaterial> remisionMateriales = new ArrayList<>();
                    for(RemisionMaterialRequest remisionMaterial: remisionRq.getMateriales()){
                        remisionMateriales.add(new RemisionMaterial(saved.getId(),remisionMaterial.getMaterialId(),remisionMaterial.getCantidad()));
                    }
                    return remisionMaterialRepository.saveAll(remisionMateriales)
                            .then(
                                    eventPublisher.publishRemisionEvent(channel, "REMISION_CREATED")
                            )
                            .thenReturn(saved)
                            .doOnError(e -> System.err.println("Error creando remisión: " + e.getMessage()));

                });

    }

    /**
     * Listar todas las remisiones desde Redis (cache)
     */
    public Flux<Remision> listar() {
        return redisTemplate.keys(keyPrefix + "*")
                .flatMap(key -> redisTemplate.opsForValue()
                        .get(key)
                        .map(json -> {
                            try {
                                return objectMapper.readValue(json, Remision.class);
                            } catch (Exception e) {
                                throw new RuntimeException("Error deserializando remisión", e);
                            }
                        })
                );
    }

    /**
     * Obtener una remisión por ID desde Redis (cache)
     */
    public Mono<Remision> obtener(Long id) {
        String redisKey = keyPrefix + id;
        return redisTemplate.opsForValue()
                .get(redisKey)
                .map(json -> {
                    try {
                        return objectMapper.readValue(json, Remision.class);
                    } catch (Exception e) {
                        throw new RuntimeException("Error deserializando Remision", e);
                    }
                });
    }

    /**
     * Actualizar remisión completa
     */

    public Mono<Remision> actualizar(Long id, Remision datos) {
        return remisionRepository.findById(id)
                .flatMap(r -> {
                    r.setNumeroRemision(datos.getNumeroRemision());
                    r.setIdUsuario(datos.getIdUsuario());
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
    public Mono<Remision> actualizarEstado(Long id, RemisionRequest remisionRequest) {
        return remisionRepository.findById(id)
                .flatMap(r -> {
                    r.setEstadoId(remisionRequest.getEstadoId());
                    r.setObservaciones(remisionRequest.getObservaciones());
                    return remisionRepository.save(r).flatMap(saved ->
                                    eventPublisher.publishRemisionEvent(channel, "REMISION_STATE_UPDATED")
                                            .thenReturn(saved))
                            .doOnError(e -> System.err.println("Error actualizando estado: " + e.getMessage()));
                });
    }

    public Mono<Remision> leerRemision(FilePart multipartFile) {
        return leerQR(multipartFile)
                .map(Long::parseLong)
                .flatMap(this::obtener);
    }


    /**
     * Listar remisiones por proveedor
     */
    public Flux<Remision> listarPorProveedor(Long proveedorId) {

    return redisTemplate.keys(keyPrefix + "*")
                .flatMap(key -> redisTemplate.opsForValue()
                        .get(key)
                        .map(json -> {
                            try {
                                return objectMapper.readValue(json, Remision.class);
                            } catch (Exception e) {
                                throw new RuntimeException("Error deserializando remisión", e);
                            }
                        })
                )
                .filter(remision -> remision.getProveedorId().equals(proveedorId));
    }

    /**
     * Generar código QR para la remisión
     * (simulado como UUID en este ejemplo)
     */

    public Mono<ResponseEntity<ByteArrayResource>> generarQr(Long id) {
        String redisKey = keyPrefix + id;
        return redisTemplate.opsForValue()
                .get(redisKey)
                .map(json -> {
                    try {
                        return objectMapper.readValue(json, Remision.class);
                    } catch (Exception e) {
                        throw new RuntimeException("Error deserializando Remision", e);
                    }
                })
                .flatMap(r->{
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


    private String generateRandomId() {
        return UUID.randomUUID().toString();
    }

    /**
     * Cancelar (desactivar) una remisión
     */

    private Mono<Remision> cancelar(Long id) {
        return remisionRepository.findById(id)
                .flatMap(r -> {
                    r.setEstadoId(4L); //
                    return remisionRepository.save(r).flatMap(saved ->
                                    eventPublisher.publishRemisionEvent(channel, "REMISION_CANCELLED")
                                            .thenReturn(saved))
                            .doOnError(e -> System.err.println("Error cancelando remisión: " + e.getMessage()));
                });
    }


    public Mono<String> leerQR(FilePart filePart) {
        return DataBufferUtils.join(filePart.content())
                .map(dataBuffer -> {
                    try {
                        byte[] bytes = new byte[dataBuffer.readableByteCount()];
                        dataBuffer.read(bytes);
                        DataBufferUtils.release(dataBuffer);

                        BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(bytes));

                        if (bufferedImage == null) {
                            throw new IllegalArgumentException("El archivo no es una imagen válida.");
                        }

                        LuminanceSource source = new BufferedImageLuminanceSource(bufferedImage);
                        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

                        Result result = new MultiFormatReader().decode(bitmap);

                        return result.getText();
                    } catch (Exception e) {
                        throw new RuntimeException("Error leyendo el QR: " + e.getMessage());
                    }
                });
    }



}
