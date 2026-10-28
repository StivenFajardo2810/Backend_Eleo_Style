package com.eleostyle.api.modules.pedido.dto;

import com.eleostyle.api.modules.medida.dto.CreateMedidaRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "Solicitud para registrar un nuevo pedido de confección")
public class CreatePedidoRequest {

    @NotNull(message = "El ID del cliente es obligatorio")
    @Schema(description = "ID del cliente existente", example = "1")
    private Long clienteId;

    @NotNull(message = "El ID de la categoría es obligatorio")
    @Schema(description = "ID de la categoría de prenda activa", example = "1")
    private Long categoriaId;

    @NotNull(message = "El ID del tipo de producto es obligatorio")
    @Schema(description = "ID del tipo de prenda activo y perteneciente a la categoría", example = "1")
    private Long tipoProductoId;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @Schema(description = "Fecha de inicio de confección (YYYY-MM-DD)", example = "2026-09-15")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha estimada de entrega es obligatoria")
    @Schema(description = "Fecha prometida de entrega (YYYY-MM-DD), debe ser >= fechaInicio", example = "2026-09-25")
    private LocalDate fechaEstimadaEntrega;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio debe ser mayor o igual a 0")
    @Schema(description = "Precio total pactado", example = "150000.00")
    private BigDecimal precio;

    @NotBlank(message = "La descripción de la prenda es obligatoria")
    @Schema(description = "Detalle y características del pedido a confeccionar", example = "Vestido de gala en seda azul rey con corte sirena")
    private String descripcion;

    @Schema(description = "Notas adicionales o instrucciones especiales del taller", example = "Cliente solicita forro interno transpirable")
    private String notas;

    @Valid
    @Schema(description = "Lista inicial opcional de medidas corporales tomadas al cliente")
    private List<CreateMedidaRequest> medidas = new ArrayList<>();

    public CreatePedidoRequest() {
    }

    public CreatePedidoRequest(Long clienteId, Long categoriaId, Long tipoProductoId,
                               LocalDate fechaInicio, LocalDate fechaEstimadaEntrega,
                               BigDecimal precio, String descripcion, String notas,
                               List<CreateMedidaRequest> medidas) {
        this.clienteId = clienteId;
        this.categoriaId = categoriaId;
        this.tipoProductoId = tipoProductoId;
        this.fechaInicio = fechaInicio;
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
        this.precio = precio;
        this.descripcion = descripcion;
        this.notas = notas;
        if (medidas != null) {
            this.medidas = medidas;
        }
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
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

    public List<CreateMedidaRequest> getMedidas() {
        return medidas;
    }

    public void setMedidas(List<CreateMedidaRequest> medidas) {
        this.medidas = medidas != null ? medidas : new ArrayList<>();
    }
}
