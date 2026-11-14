package com.eleostyle.api.modules.catalogo.dto;

import java.util.ArrayList;
import java.util.List;

public class CategoriaDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private Boolean activo;
    private List<TipoProductoDTO> tiposProducto = new ArrayList<>();

    public CategoriaDTO() {
    }

    public CategoriaDTO(Long id, String nombre, String descripcion, Boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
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

