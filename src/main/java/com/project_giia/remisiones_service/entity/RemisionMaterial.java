package com.project_giia.remisiones_service.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Getter
@Setter
@Table("Remisiones_Materiales")
public class RemisionMaterial {
    @Id
    private Long id;

    @Column("remision_id")
    private Long remisionId;

    @Column("material_id")
    private Long materialId;

    @Column("cantidad")
    private BigDecimal cantidad;

	
 // Getter
    public Long getId() {
		return id;
	}
    
	public Long getRemisionId() {
		return remisionId;
	}

	public Long getMaterialId() {
		return materialId;
	}
	
	public BigDecimal getCantidad() {
		return cantidad;
	}
	
	
	// Setter
	public void setId(Long id) {
	    this.id = id;
	}

	public void setRemisionId(Long remisionId) {
	    this.remisionId = remisionId;
	}
	
	public void setMaterialId(Long materialId) {
	    this.materialId = materialId;
	}

	public void setCantidad(BigDecimal cantidad) {
	    this.cantidad = cantidad;
	}
	
}
