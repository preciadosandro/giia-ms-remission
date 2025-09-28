package com.project_giia.remisiones_service.clients;

import com.project_giia.remisiones_service.entity.Remision;
import com.project_giia.remisiones_service.entity.RemisionMaterial;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class DataManagementClient {

    private final WebClient proveedoresClient;
    private final WebClient materialesClient;

    public DataManagementClient(
            @Value("${proveedores-service.url}") String proveedoresUrl,
            @Value("${materiales-service.url}") String materialesUrl
    ) {
        this.proveedoresClient = WebClient.builder()
                .baseUrl(proveedoresUrl)
                .build();

        this.materialesClient = WebClient.builder()
                .baseUrl(materialesUrl)
                .build();
    }

    /**
     * Validar proveedor por ID
     * GET {{proveedores-service.url}}/api/proveedores/{id}
     * Nota: se mapea en una entidad Remision porque depende de tu diseño,
     * normalmente sería un Proveedor, pero aquí usas tus entidades locales.
     */
    public Mono<Remision> getProveedorById(Long id) {
        return proveedoresClient.get()
                .uri("/api/proveedores/{id}", id)
                .retrieve()
                .bodyToMono(Remision.class);
    }

    /**
     * Validar material por ID
     * GET {{materiales-service.url}}/api/materiales/{id}
     * Nota: se mapea en una entidad RemisionMaterial por tu decisión de diseño.
     */
    public Mono<RemisionMaterial> getMaterialById(Long id) {
        return materialesClient.get()
                .uri("/api/materiales/{id}", id)
                .retrieve()
                .bodyToMono(RemisionMaterial.class);
    }

    /**
     * Actualizar inventario de un material
     * PUT {{materiales-service.url}}/api/materiales/{id}/inventario
     */
    public Mono<Void> actualizarInventario(Long materialId, Double cantidad) {
        return materialesClient.put()
                .uri("/api/materiales/{id}/inventario", materialId)
                .bodyValue(cantidad)
                .retrieve()
                .bodyToMono(Void.class);
    }
}
