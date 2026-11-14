package com.eleostyle.api.modules.pedido.dto;

import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public class CambiarEstadoRequest {

    @NotNull(message = "El nuevo estado es requerido")
    private EstadoPedido nuevoEstado;

    private String motivoONota;

    private String usuarioEmail;

    public CambiarEstadoRequest() {
    }

    public CambiarEstadoRequest(EstadoPedido nuevoEstado, String motivoONota) {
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

    public String getUsuarioEmail() {
        return usuarioEmail;
    }

    public void setUsuarioEmail(String usuarioEmail) {
        this.usuarioEmail = usuarioEmail;
    }
}

