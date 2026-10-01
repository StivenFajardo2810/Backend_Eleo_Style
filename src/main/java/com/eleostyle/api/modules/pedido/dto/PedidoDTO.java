package com.eleostyle.api.modules.pedido.dto;

import com.eleostyle.api.modules.catalogo.dto.CategoriaDTO;
import com.eleostyle.api.modules.catalogo.dto.TipoProductoDTO;
import com.eleostyle.api.modules.cliente.dto.ClienteDTO;
import com.eleostyle.api.modules.medida.dto.MedidaDTO;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.Pedido;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "Detalle completo de un pedido con todas sus medidas, cliente e historial")
public class PedidoDTO {

    @Schema(description = "ID único del pedido", example = "1")
    private Long id;

    @Schema(description = "Código único del pedido", example = "PED-2026-0001")
    private String codigo;

    @Schema(description = "Información del cliente asociado")
    private ClienteDTO cliente;

    @Schema(description = "Categoría de la prenda")
    private CategoriaDTO categoria;

    @Schema(description = "Tipo de producto")
    private TipoProductoDTO tipoProducto;

    @Schema(description = "Fecha de inicio de confección")
    private LocalDate fechaInicio;

    @Schema(description = "Fecha estimada de entrega")
    private LocalDate fechaEstimadaEntrega;

    @Schema(description = "Fecha real de entrega (si ya fue entregado)")
    private LocalDate fechaEntregaReal;

    @Schema(description = "Precio pactado")
    private BigDecimal precio;

    @Schema(description = "Descripción detallada de la prenda")
    private String descripcion;

    @Schema(description = "Estado actual del pedido")
    private EstadoPedido estado;

    @Schema(description = "Notas adicionales o instrucciones")
    private String notas;

    @Schema(description = "Fecha y hora de creación")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Fecha y hora de última actualización")
    private LocalDateTime fechaActualizacion;

    @Schema(description = "Medidas corporales registradas para este pedido")
    private List<MedidaDTO> medidas = new ArrayList<>();

    @Schema(description = "Historial cronológico de cambios de estado")
    private List<HistorialEstadoDTO> historialEstados = new ArrayList<>();

    public PedidoDTO() {
    }

    public PedidoDTO(Long id, String codigo, ClienteDTO cliente, CategoriaDTO categoria,
                     TipoProductoDTO tipoProducto, LocalDate fechaInicio, LocalDate fechaEstimadaEntrega,
                     LocalDate fechaEntregaReal, BigDecimal precio, String descripcion,
                     EstadoPedido estado, String notas, LocalDateTime fechaCreacion,
                     LocalDateTime fechaActualizacion, List<MedidaDTO> medidas,
                     List<HistorialEstadoDTO> historialEstados) {
        this.id = id;
        this.codigo = codigo;
        this.cliente = cliente;
        this.categoria = categoria;
        this.tipoProducto = tipoProducto;
        this.fechaInicio = fechaInicio;
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
        this.fechaEntregaReal = fechaEntregaReal;
        this.precio = precio;
        this.descripcion = descripcion;
        this.estado = estado;
        this.notas = notas;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.medidas = medidas != null ? medidas : new ArrayList<>();
        this.historialEstados = historialEstados != null ? historialEstados : new ArrayList<>();
    }

    public static PedidoDTO fromEntity(Pedido pedido) {
        if (pedido == null) {
            return null;
        }

        List<MedidaDTO> medidasDto = pedido.getMedidas() != null
                ? pedido.getMedidas().stream().map(MedidaDTO::fromEntity).toList()
                : new ArrayList<>();

        List<HistorialEstadoDTO> historialDto = pedido.getHistorialEstados() != null
                ? pedido.getHistorialEstados().stream().map(HistorialEstadoDTO::fromEntity).toList()
                : new ArrayList<>();

        return new PedidoDTO(
                pedido.getId(),
                pedido.getCodigo(),
                pedido.getCliente() != null ? ClienteDTO.fromEntity(pedido.getCliente()) : null,
                pedido.getCategoria() != null ? CategoriaDTO.fromEntity(pedido.getCategoria(), false) : null,
                pedido.getTipoProducto() != null ? TipoProductoDTO.fromEntity(pedido.getTipoProducto()) : null,
                pedido.getFechaInicio(),
                pedido.getFechaEstimadaEntrega(),
                pedido.getFechaEntregaReal(),
                pedido.getPrecio(),
                pedido.getDescripcion(),
                pedido.getEstado(),
                pedido.getNotas(),
                pedido.getFechaCreacion(),
                pedido.getFechaActualizacion(),
                medidasDto,
                historialDto
        );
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

    public ClienteDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteDTO cliente) {
        this.cliente = cliente;
    }

    public CategoriaDTO getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaDTO categoria) {
        this.categoria = categoria;
    }

    public TipoProductoDTO getTipoProducto() {
        return tipoProducto;
    }

    public void setTipoProducto(TipoProductoDTO tipoProducto) {
        this.tipoProducto = tipoProducto;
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
        this.medidas = medidas != null ? medidas : new ArrayList<>();
    }

    public List<HistorialEstadoDTO> getHistorialEstados() {
        return historialEstados;
    }

    public void setHistorialEstados(List<HistorialEstadoDTO> historialEstados) {
        this.historialEstados = historialEstados != null ? historialEstados : new ArrayList<>();
    }
}
