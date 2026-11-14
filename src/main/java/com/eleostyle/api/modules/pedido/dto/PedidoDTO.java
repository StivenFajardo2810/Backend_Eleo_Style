package com.eleostyle.api.modules.pedido.dto;

import com.eleostyle.api.modules.pedido.entity.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PedidoDTO {

    private Long id;
    private String codigo;

    private Long clienteId;
    private String clienteNombre;
    private String clienteTelefono;
    private String clienteEmail;

    private Long categoriaId;
    private String categoriaNombre;

    private Long tipoProductoId;
    private String tipoProductoNombre;

    private LocalDate fechaInicio;
    private LocalDate fechaEstimadaEntrega;
    private LocalDate fechaEntregaReal;

    private BigDecimal precio;
    private String descripcion;
    private EstadoPedido estado;
    private String notas;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    private List<MedidaDTO> medidas = new ArrayList<>();
    private List<HistorialDTO> historialEstados = new ArrayList<>();

    public PedidoDTO() {
    }

    public static class MedidaDTO {
        private Long id;
        private String nombreMedida;
        private BigDecimal valor;
        private String unidad;

        public MedidaDTO() {
        }

        public MedidaDTO(Long id, String nombreMedida, BigDecimal valor, String unidad) {
            this.id = id;
            this.nombreMedida = nombreMedida;
            this.valor = valor;
            this.unidad = unidad;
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

    public static class HistorialDTO {
        private Long id;
        private EstadoPedido estadoAnterior;
        private EstadoPedido estadoNuevo;
        private String motivoONota;
        private String cambiadoPorUsuario;
        private LocalDateTime fechaCambio;

        public HistorialDTO() {
        }

        public HistorialDTO(Long id, EstadoPedido estadoAnterior, EstadoPedido estadoNuevo,
                            String motivoONota, String cambiadoPorUsuario, LocalDateTime fechaCambio) {
            this.id = id;
            this.estadoAnterior = estadoAnterior;
            this.estadoNuevo = estadoNuevo;
            this.motivoONota = motivoONota;
            this.cambiadoPorUsuario = cambiadoPorUsuario;
            this.fechaCambio = fechaCambio;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public EstadoPedido getEstadoAnterior() {
            return estadoAnterior;
        }

        public void setEstadoAnterior(EstadoPedido estadoAnterior) {
            this.estadoAnterior = estadoAnterior;
        }

        public EstadoPedido getEstadoNuevo() {
            return estadoNuevo;
        }

        public void setEstadoNuevo(EstadoPedido estadoNuevo) {
            this.estadoNuevo = estadoNuevo;
        }

        public String getMotivoONota() {
            return motivoONota;
        }

        public void setMotivoONota(String motivoONota) {
            this.motivoONota = motivoONota;
        }

        public String getCambiadoPorUsuario() {
            return cambiadoPorUsuario;
        }

        public void setCambiadoPorUsuario(String cambiadoPorUsuario) {
            this.cambiadoPorUsuario = cambiadoPorUsuario;
        }

        public LocalDateTime getFechaCambio() {
            return fechaCambio;
        }

        public void setFechaCambio(LocalDateTime fechaCambio) {
            this.fechaCambio = fechaCambio;
        }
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

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getClienteTelefono() {
        return clienteTelefono;
    }

    public void setClienteTelefono(String clienteTelefono) {
        this.clienteTelefono = clienteTelefono;
    }

    public String getClienteEmail() {
        return clienteEmail;
    }

    public void setClienteEmail(String clienteEmail) {
        this.clienteEmail = clienteEmail;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
    }

    public Long getTipoProductoId() {
        return tipoProductoId;
    }

    public void setTipoProductoId(Long tipoProductoId) {
        this.tipoProductoId = tipoProductoId;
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
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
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

    public List<MedidaDTO> getMedidas() {
        return medidas;
    }

    public void setMedidas(List<MedidaDTO> medidas) {
        this.medidas = medidas;
    }

    public List<HistorialDTO> getHistorialEstados() {
        return historialEstados;
    }

    public void setHistorialEstados(List<HistorialDTO> historialEstados) {
        this.historialEstados = historialEstados;
    }
}

