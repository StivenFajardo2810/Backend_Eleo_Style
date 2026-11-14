package com.eleostyle.api.modules.pedido.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class MedidaRequest {

    @NotBlank(message = "El nombre de la medida es requerido")
    private String nombreMedida;

    @NotNull(message = "El valor de la medida es requerido")
    private BigDecimal valor;

    private String unidad = "cm";

    public MedidaRequest() {
    }

    public MedidaRequest(String nombreMedida, BigDecimal valor, String unidad) {
        this.nombreMedida = nombreMedida;
        this.valor = valor;
        this.unidad = unidad;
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
        this.unidad = unidad;
    }
}

