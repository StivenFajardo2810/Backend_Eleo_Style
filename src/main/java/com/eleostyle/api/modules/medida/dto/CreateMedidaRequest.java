package com.eleostyle.api.modules.medida.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Solicitud para registrar o agregar una medida a un pedido")
public class CreateMedidaRequest {

    @NotBlank(message = "El nombre de la medida es obligatorio")
    @Size(max = 100, message = "El nombre de la medida no puede superar los 100 caracteres")
    @Schema(description = "Nombre o parte del cuerpo (ej: Busto, Cintura, Largo de falda)", example = "Busto")
    private String nombreMedida;

    @NotNull(message = "El valor numérico de la medida es obligatorio")
    @DecimalMin(value = "0.01", message = "El valor de la medida debe ser mayor a 0")
    @Schema(description = "Valor numérico de la medida", example = "92.50")
    private BigDecimal valor;

    @Size(max = 20, message = "La unidad no puede superar los 20 caracteres")
    @Schema(description = "Unidad de medida (por defecto cm)", example = "cm", defaultValue = "cm")
    private String unidad = "cm";

    public CreateMedidaRequest() {
    }

    public CreateMedidaRequest(String nombreMedida, BigDecimal valor, String unidad) {
        this.nombreMedida = nombreMedida;
        this.valor = valor;
        this.unidad = (unidad != null && !unidad.isBlank()) ? unidad : "cm";
    }

    public String getNombreMedida() {
        return nombreMedida;
    }

    public void setNombreMedida(String nombreMedida) {
        this.nombreMedida = nombreMedida;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = (unidad != null && !unidad.isBlank()) ? unidad : "cm";
    }
}
