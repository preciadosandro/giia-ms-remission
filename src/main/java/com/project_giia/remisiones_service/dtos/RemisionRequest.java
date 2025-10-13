package com.project_giia.remisiones_service.dtos;

import com.project_giia.remisiones_service.dtos.RemisionMaterialRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "DTO para crear una nueva remisión con materiales asociados")
@Builder
public class RemisionRequest {


    @Schema(description = "ID del proveedor que realiza la remisión", example = "101")
    private Long proveedorId;

    @Schema(description = "ID del usuario que realiza la remisión", example = "2")
    private Long usuarioId;

    @Schema(description = "1 para salida, 0 para entrada", example = "0")
    private String tipo;

    @Schema(description = "Estado inicial de la remisión", example = "1")
    private Long estadoId;

    @Schema(description = "Observaciones", example = "todo correcto")
    private String observaciones;

    @Schema(description = "Lista de materiales con cantidades")
    private List<RemisionMaterialRequest> materiales;

}