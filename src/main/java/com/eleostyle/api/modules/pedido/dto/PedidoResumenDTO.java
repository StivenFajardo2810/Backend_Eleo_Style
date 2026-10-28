package com.eleostyle.api.modules.pedido.dto;

import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.Pedido;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Resumen ligero de pedido optimizado para grillas y listados de alto rendimiento")
public class PedidoResumenDTO {

    @Schema(description = "ID único del pedido", example = "1")
    private Long id;

    @Schema(description = "Código legible único", example = "PED-2026-0001")
    private String codigo;

    @Schema(description = "ID del cliente", example = "1")
    private Long clienteId;

    @Schema(description = "Nombre completo del cliente", example = "María Gómez")
    private String clienteNombre;

    @Schema(description = "Teléfono de contacto del cliente", example = "+57 300 1234567")
    private String clienteTelefono;

    @Schema(description = "ID de la categoría", example = "1")
    private Long categoriaId;

    @Schema(description = "Nombre de la categoría", example = "Vestidos")
    private String categoriaNombre;

    @Schema(description = "ID del tipo de producto", example = "1")
    private Long tipoProductoId;

    @Schema(description = "Nombre del tipo de producto", example = "Vestido de Gala")
    private String tipoProductoNombre;

    @Schema(description = "Fecha de inicio")
    private LocalDate fechaInicio;

    @Schema(description = "Fecha estimada de entrega")
    private LocalDate fechaEstimadaEntrega;

    @Schema(description = "Fecha real de entrega (si ya fue entregado)")
    private LocalDate fechaEntregaReal;

    @Schema(description = "Precio pactado")
    private BigDecimal precio;

    @Schema(description = "Estado actual del pedido")
    private EstadoPedido estado;

    @Schema(description = "Cantidad de medidas registradas", example = "4")
    private int cantidadMedidas;

    public PedidoResumenDTO() {
    }

    public PedidoResumenDTO(Long id, String codigo, Long clienteId, String clienteNombre, String clienteTelefono,
                            Long categoriaId, String categoriaNombre, Long tipoProductoId, String tipoProductoNombre,
                            LocalDate fechaInicio, LocalDate fechaEstimadaEntrega, LocalDate fechaEntregaReal,
                            BigDecimal precio, EstadoPedido estado, int cantidadMedidas) {
        this.id = id;
        this.codigo = codigo;
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.clienteTelefono = clienteTelefono;
        this.categoriaId = categoriaId;
        this.categoriaNombre = categoriaNombre;
        this.tipoProductoId = tipoProductoId;
        this.tipoProductoNombre = tipoProductoNombre;
        this.fechaInicio = fechaInicio;
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
        this.fechaEntregaReal = fechaEntregaReal;
        this.precio = precio;
        this.estado = estado;
        this.cantidadMedidas = cantidadMedidas;
    }

    public static PedidoResumenDTO fromEntity(Pedido pedido) {
        if (pedido == null) {
            return null;
        }
        return new PedidoResumenDTO(
                pedido.getId(),
                pedido.getCodigo(),
                pedido.getCliente() != null ? pedido.getCliente().getId() : null,
                pedido.getCliente() != null ? pedido.getCliente().getNombre() : null,
                pedido.getCliente() != null ? pedido.getCliente().getTelefono() : null,
                pedido.getCategoria() != null ? pedido.getCategoria().getId() : null,
                pedido.getCategoria() != null ? pedido.getCategoria().getNombre() : null,
                pedido.getTipoProducto() != null ? pedido.getTipoProducto().getId() : null,
                pedido.getTipoProducto() != null ? pedido.getTipoProducto().getNombre() : null,
                pedido.getFechaInicio(),
                pedido.getFechaEstimadaEntrega(),
                pedido.getFechaEntregaReal(),
                pedido.getPrecio(),
                pedido.getEstado(),
                pedido.getMedidas() != null ? pedido.getMedidas().size() : 0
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

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public int getCantidadMedidas() {
        return cantidadMedidas;
    }

    public void setCantidadMedidas(int cantidadMedidas) {
        this.cantidadMedidas = cantidadMedidas;
    }
}
