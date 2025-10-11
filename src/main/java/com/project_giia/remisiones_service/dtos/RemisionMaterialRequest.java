package com.project_giia.remisiones_service.dtos;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Getter
@Setter
public class RemisionMaterialRequest {

    private Long materialId;
    private BigDecimal cantidad;

}
