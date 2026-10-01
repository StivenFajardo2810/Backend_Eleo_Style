package com.eleostyle.api.modules.catalogo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear un nuevo tipo de producto")
public class CreateTipoProductoRequest {

    @NotNull(message = "El ID de la categoría es obligatorio")
    @Schema(example = "1")
    private Long categoriaId;

    @NotBlank(message = "El nombre del tipo de producto es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Schema(example = "Vestido de Novia")
    private String nombre;

    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    @Schema(example = "Diseño exclusivo y confección sobre medidas nupciales")
    private String descripcion;

    public CreateTipoProductoRequest() {
    }

    public CreateTipoProductoRequest(Long categoriaId, String nombre, String descripcion) {
        this.categoriaId = categoriaId;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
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
}
