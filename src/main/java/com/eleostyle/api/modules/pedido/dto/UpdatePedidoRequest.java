package com.eleostyle.api.modules.pedido.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Solicitud para actualizar los datos generales de un pedido")
public class UpdatePedidoRequest {

    @NotNull(message = "El ID de la categoría es obligatorio")
    @Schema(description = "ID de la categoría de prenda", example = "1")
    private Long categoriaId;

    @NotNull(message = "El ID del tipo de producto es obligatorio")
    @Schema(description = "ID del tipo de prenda perteneciente a la categoría", example = "1")
    private Long tipoProductoId;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @Schema(description = "Fecha de inicio de confección (YYYY-MM-DD)", example = "2026-09-15")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha estimada de entrega es obligatoria")
    @Schema(description = "Fecha prometida de entrega (YYYY-MM-DD)", example = "2026-09-28")
    private LocalDate fechaEstimadaEntrega;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio debe ser mayor o igual a 0")
    @Schema(description = "Precio pactado", example = "165000.00")
    private BigDecimal precio;

    @NotBlank(message = "La descripción de la prenda es obligatoria")
    @Schema(description = "Descripción de la prenda", example = "Vestido de gala ajustado con encaje")
    private String descripcion;

    @Schema(description = "Notas adicionales o instrucciones del taller", example = "Se agrega cinturón de pedrería")
    private String notas;

    public UpdatePedidoRequest() {
    }

    public UpdatePedidoRequest(Long categoriaId, Long tipoProductoId, LocalDate fechaInicio,
                               LocalDate fechaEstimadaEntrega, BigDecimal precio,
                               String descripcion, String notas) {
        this.categoriaId = categoriaId;
        this.tipoProductoId = tipoProductoId;
        this.fechaInicio = fechaInicio;
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
        this.precio = precio;
        this.descripcion = descripcion;
        this.notas = notas;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public Long getTipoProductoId() {
        return tipoProductoId;
    }

    public void setTipoProductoId(Long tipoProductoId) {
        this.tipoProductoId = tipoProductoId;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaEstimadaEntrega() {
        return fechaEstimadaEntrega;
    }

    public void setFechaEstimadaEntrega(LocalDate fechaEstimadaEntrega) {
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }
}
