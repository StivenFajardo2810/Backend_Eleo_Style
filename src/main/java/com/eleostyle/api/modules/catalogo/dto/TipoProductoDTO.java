package com.eleostyle.api.modules.catalogo.dto;

import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información del tipo específico de producto")
public class TipoProductoDTO {

    private Long id;
    private Long categoriaId;
    private String categoriaNombre;
    private String nombre;
    private String descripcion;
    private Boolean activo;

    public TipoProductoDTO() {
    }

    public TipoProductoDTO(Long id, Long categoriaId, String categoriaNombre, String nombre, String descripcion, Boolean activo) {
        this.id = id;
        this.categoriaId = categoriaId;
        this.categoriaNombre = categoriaNombre;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
    }

    public static TipoProductoDTO fromEntity(TipoProducto tipo) {
        if (tipo == null) return null;
        return new TipoProductoDTO(
                tipo.getId(),
                tipo.getCategoria() != null ? tipo.getCategoria().getId() : null,
                tipo.getCategoria() != null ? tipo.getCategoria().getNombre() : null,
                tipo.getNombre(),
                tipo.getDescripcion(),
                tipo.getActivo()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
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
