package com.project_giia.remisiones_service.dtos;

import java.math.BigDecimal;

public class RemisionMaterialRequest {

    private Long remisionId;
    private Long materialId;
    private BigDecimal cantidad;

    public Long getRemisionId() {
        return remisionId;
    }

    public void setRemisionId(Long remisionId) {
        this.remisionId = remisionId;
    }

    public Long getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Long materialId) {
        this.materialId = materialId;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }
}
