package com.eleostyle.api.modules.catalogo.dto;

import com.eleostyle.api.modules.catalogo.entity.Categoria;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Información de categoría de prendas")
public class CategoriaDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private Boolean activo;
    private List<TipoProductoDTO> tiposProducto;

    public CategoriaDTO() {
    }

    public CategoriaDTO(Long id, String nombre, String descripcion, Boolean activo, List<TipoProductoDTO> tiposProducto) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
        this.tiposProducto = tiposProducto;
    }

    public static CategoriaDTO fromEntity(Categoria categoria, boolean includeChildren) {
        if (categoria == null) return null;
        List<TipoProductoDTO> hijos = null;
        if (includeChildren && categoria.getTiposProducto() != null) {
            hijos = categoria.getTiposProducto().stream()
                    .map(TipoProductoDTO::fromEntity)
                    .toList();
        }
        return new CategoriaDTO(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion(),
                categoria.getActivo(),
                hijos
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public List<TipoProductoDTO> getTiposProducto() {
        return tiposProducto;
    }

    public void setTiposProducto(List<TipoProductoDTO> tiposProducto) {
        this.tiposProducto = tiposProducto;
    }
}
