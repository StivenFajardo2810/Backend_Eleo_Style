package com.eleostyle.api.modules.inventario.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class CreatePrendaInventarioRequest {
    @NotBlank @Size(max = 50)
    private String referencia;
    @NotBlank @Size(max = 150)
    private String nombre;
    private Long categoriaId;
    private Long tipoProductoId;
    @Size(max = 30) private String talla;
    @Size(max = 50) private String color;
    @NotNull @Min(0) private Integer cantidad;
    @NotNull @DecimalMin("0.00") private BigDecimal precioVenta;
    @Size(max = 500) private String descripcion;

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public Long getTipoProductoId() { return tipoProductoId; }
    public void setTipoProductoId(Long tipoProductoId) { this.tipoProductoId = tipoProductoId; }
    public String getTalla() { return talla; }
    public void setTalla(String talla) { this.talla = talla; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
