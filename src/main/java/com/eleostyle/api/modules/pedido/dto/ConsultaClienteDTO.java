package com.eleostyle.api.modules.pedido.dto;

import com.eleostyle.api.modules.cliente.dto.ClienteDTO;

import java.util.ArrayList;
import java.util.List;

public class ConsultaClienteDTO {
    private ClienteDTO cliente;
    private int totalPedidos;
    private int pendientes;
    private int proximosATerminar;
    private int listosParaEntregar;
    private int entregados;
    private List<PedidoSeguimientoDTO> pedidos = new ArrayList<>();

    public ConsultaClienteDTO() {
    }

    public ConsultaClienteDTO(ClienteDTO cliente, List<PedidoSeguimientoDTO> pedidos, int pendientes,
            int proximosATerminar, int listosParaEntregar, int entregados) {
        this.cliente = cliente;
        this.pedidos = pedidos;
        this.totalPedidos = pedidos != null ? pedidos.size() : 0;
        this.pendientes = pendientes;
        this.proximosATerminar = proximosATerminar;
        this.listosParaEntregar = listosParaEntregar;
        this.entregados = entregados;
    }

    public ClienteDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteDTO cliente) {
        this.cliente = cliente;
    }

    public int getTotalPedidos() {
        return totalPedidos;
    }

    public void setTotalPedidos(int totalPedidos) {
        this.totalPedidos = totalPedidos;
    }

    public int getPendientes() {
        return pendientes;
    }

    public void setPendientes(int pendientes) {
        this.pendientes = pendientes;
    }

    public int getProximosATerminar() {
        return proximosATerminar;
    }

    public void setProximosATerminar(int proximosATerminar) {
        this.proximosATerminar = proximosATerminar;
    }

    public int getListosParaEntregar() {
        return listosParaEntregar;
    }

    public void setListosParaEntregar(int listosParaEntregar) {
        this.listosParaEntregar = listosParaEntregar;
    }

    public int getEntregados() {
        return entregados;
    }

    public void setEntregados(int entregados) {
        this.entregados = entregados;
    }

    public List<PedidoSeguimientoDTO> getPedidos() {
        return pedidos;
    }

    public void setPedidos(List<PedidoSeguimientoDTO> pedidos) {
        this.pedidos = pedidos;
        this.totalPedidos = pedidos != null ? pedidos.size() : 0;
    }
}
