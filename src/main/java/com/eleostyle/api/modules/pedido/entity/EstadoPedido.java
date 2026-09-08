package com.eleostyle.api.modules.pedido.entity;

/**
 * Enumeración que representa los estados del ciclo de vida de un pedido.
 */
public enum EstadoPedido {
    EN_PROCESO("En proceso"),
    LISTO_PARA_ENTREGAR("Listo para entregar"),
    ENTREGADO("Entregado");

    private final String descripcion;

    EstadoPedido(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
