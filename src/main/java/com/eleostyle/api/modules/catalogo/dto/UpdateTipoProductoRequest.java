package com.eleostyle.api.modules.catalogo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para actualizar un tipo de producto")
public class UpdateTipoProductoRequest {

    @NotBlank(message = "El nombre del tipo de producto es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Schema(example = "Vestido de Novia y Ceremonia")
    private String nombre;

    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    @Schema(example = "Diseño exclusivo y confección sobre medidas nupciales y ceremonias")
    private String descripcion;

    @NotNull(message = "El estado activo es obligatorio")
    @Schema(example = "true")
    private Boolean activo;

    public UpdateTipoProductoRequest() {
    }

    public UpdateTipoProductoRequest(String nombre, String descripcion, Boolean activo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
