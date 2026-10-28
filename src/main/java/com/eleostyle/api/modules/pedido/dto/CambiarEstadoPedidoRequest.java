package com.eleostyle.api.modules.pedido.dto;

import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Solicitud para cambiar el estado de un pedido y dejar trazabilidad en auditoría")
public class CambiarEstadoPedidoRequest {

    @NotNull(message = "El nuevo estado es obligatorio")
    @Schema(description = "Nuevo estado del pedido", example = "LISTO_PARA_ENTREGAR", allowableValues = {"EN_PROCESO", "LISTO_PARA_ENTREGAR", "ENTREGADO"})
    private EstadoPedido nuevoEstado;

    @Schema(description = "Motivo o nota explicativa del cambio de estado", example = "Prenda finalizada tras última prueba")
    private String motivoONota;

    public CambiarEstadoPedidoRequest() {
    }

    public CambiarEstadoPedidoRequest(EstadoPedido nuevoEstado, String motivoONota) {
        this.nuevoEstado = nuevoEstado;
        this.motivoONota = motivoONota;
    }

    public EstadoPedido getNuevoEstado() {
        return nuevoEstado;
    }

    public void setNuevoEstado(EstadoPedido nuevoEstado) {
        this.nuevoEstado = nuevoEstado;
    }

    public String getMotivoONota() {
        return motivoONota;
    }

    public void setMotivoONota(String motivoONota) {
        this.motivoONota = motivoONota;
    }
}
