package com.project_giia.remisiones_service.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Getter
@Setter
@Table("Remisiones")
public class Remision {
    @Id
    private Long id;

    @Column("numero_remision")
    private String numeroRemision;

    @Column("proveedor_id")
    private Long proveedorId;

    @Column("fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column("estado_id")
    private Long estadoId;

    @Column("usuario_id")
    private Long usuarioId;
    
    
    // Getter
    public Long getId() {
		return id;
	}
    
	public String getNumeroRemision() {
		return numeroRemision;
	}

	public Long getProveedorId() {
		return proveedorId;
	}
	
	public Long getEstadoId() {
		return estadoId;
	}
	
	public Long getUsuarioId() {
		return usuarioId;
	}
	
	// Setter
	public void setNumeroRemision(String numeroRemision) {
	    this.numeroRemision = numeroRemision;
	}

	public void setProveedorId(Long proveedorId) {
	    this.proveedorId = proveedorId;
	}
	
	public void setEstadoId(Long estadoId) {
	    this.estadoId = estadoId;
	}

	public void setUsuarioId(Long usuarioId) {
	    this.usuarioId = usuarioId;
	}
}
