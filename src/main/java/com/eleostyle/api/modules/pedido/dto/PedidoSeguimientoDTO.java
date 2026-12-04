package com.eleostyle.api.modules.pedido.dto;

import com.eleostyle.api.modules.pedido.entity.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class PedidoSeguimientoDTO {
    private Long id;
    private String codigo;
    private String categoriaNombre;
    private String tipoProductoNombre;
    private LocalDate fechaInicio;
    private LocalDate fechaEstimadaEntrega;
    private LocalDate fechaEntregaReal;
    private BigDecimal precio;
    private String descripcion;
    private EstadoPedido estado;
    private String estadoDescripcion;
    private String notas;
    private Long diasRestantes;
    private boolean proximoATerminar;
    private boolean vencido;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private List<PedidoDTO.MedidaDTO> medidas;
    private List<PedidoDTO.HistorialDTO> historialEstados;

    public PedidoSeguimientoDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
    }

    public String getTipoProductoNombre() {
        return tipoProductoNombre;
    }

    public void setTipoProductoNombre(String tipoProductoNombre) {
        this.tipoProductoNombre = tipoProductoNombre;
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

    public LocalDate getFechaEntregaReal() {
        return fechaEntregaReal;
    }

    public void setFechaEntregaReal(LocalDate fechaEntregaReal) {
        this.fechaEntregaReal = fechaEntregaReal;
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

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
        this.estadoDescripcion = estado != null ? estado.getDescripcion() : null;
    }

    public String getEstadoDescripcion() {
        return estadoDescripcion;
    }

    public void setEstadoDescripcion(String estadoDescripcion) {
        this.estadoDescripcion = estadoDescripcion;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public Long getDiasRestantes() {
        return diasRestantes;
    }

    public void setDiasRestantes(Long diasRestantes) {
        this.diasRestantes = diasRestantes;
    }

    public boolean isProximoATerminar() {
        return proximoATerminar;
    }

    public void setProximoATerminar(boolean proximoATerminar) {
        this.proximoATerminar = proximoATerminar;
    }

    public boolean isVencido() {
        return vencido;
    }

    public void setVencido(boolean vencido) {
        this.vencido = vencido;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public List<PedidoDTO.MedidaDTO> getMedidas() {
        return medidas;
    }

    public void setMedidas(List<PedidoDTO.MedidaDTO> medidas) {
        this.medidas = medidas;
    }

    public List<PedidoDTO.HistorialDTO> getHistorialEstados() {
        return historialEstados;
    }

    public void setHistorialEstados(List<PedidoDTO.HistorialDTO> historialEstados) {
        this.historialEstados = historialEstados;
    }
}
