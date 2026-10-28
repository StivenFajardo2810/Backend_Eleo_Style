package com.eleostyle.api.modules.medida.dto;

import com.eleostyle.api.modules.medida.entity.MedidaPedido;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Representación pública de una medida tomada para un pedido")
public class MedidaDTO {

    @Schema(description = "ID único de la medida", example = "1")
    private Long id;

    @Schema(description = "Nombre o parte del cuerpo", example = "Cintura")
    private String nombreMedida;

    @Schema(description = "Valor de la medida", example = "68.00")
    private BigDecimal valor;

    @Schema(description = "Unidad de medida", example = "cm")
    private String unidad;

    public MedidaDTO() {
    }

    public MedidaDTO(Long id, String nombreMedida, BigDecimal valor, String unidad) {
        this.id = id;
        this.nombreMedida = nombreMedida;
        this.valor = valor;
        this.unidad = unidad;
    }

    public static MedidaDTO fromEntity(MedidaPedido entity) {
        if (entity == null) {
            return null;
        }
        return new MedidaDTO(
                entity.getId(),
                entity.getNombreMedida(),
                entity.getValor(),
                entity.getUnidad()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
