package com.eleostyle.api.modules.dashboard.dto;

import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Schema(description = "Métricas y resumen ejecutivo para el panel principal compatible con el frontend")
public class DashboardDTO {

    // Campos exactos que consume DashboardResponse en el frontend
    private long totalPedidosEnProceso;
    private long totalPedidosListos;
    private long totalPedidosMes;
    private BigDecimal ingresosMes = BigDecimal.ZERO;
    private long totalClientes;
    private List<PedidoAlertaDTO> pedidosProximosAVencer = new ArrayList<>();
    private List<PedidoAlertaDTO> pedidosAtrasados = new ArrayList<>();
    private List<CategoriaMetricaDTO> distribucionCategorias = new ArrayList<>();

    // Campos de compatibilidad general
    private long totalPedidos;
    private long pedidosEnProceso;
    private long pedidosListos;
    private long pedidosEntregados;
    private BigDecimal ingresosTotales = BigDecimal.ZERO;
    private List<PedidoResumenDTO> pedidosRecientes = new ArrayList<>();
    private List<PedidoResumenDTO> proximasEntregas = new ArrayList<>();
    private Map<String, Long> distribucionEstados = new HashMap<>();

    public DashboardDTO() {
    }

    public static class PedidoAlertaDTO {
        private Long id;
        private String codigo;
        private String clienteNombre;
        private String tipoProductoNombre;
        private LocalDate fechaEntregaEstimada;
        private long diasDiferencia;

        public PedidoAlertaDTO() {
        }

        public PedidoAlertaDTO(Long id, String codigo, String clienteNombre, String tipoProductoNombre,
                               LocalDate fechaEntregaEstimada, long diasDiferencia) {
            this.id = id;
            this.codigo = codigo;
            this.clienteNombre = clienteNombre;
            this.tipoProductoNombre = tipoProductoNombre;
            this.fechaEntregaEstimada = fechaEntregaEstimada;
            this.diasDiferencia = diasDiferencia;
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

        public String getClienteNombre() {
            return clienteNombre;
        }

        public void setClienteNombre(String clienteNombre) {
            this.clienteNombre = clienteNombre;
        }

        public String getTipoProductoNombre() {
            return tipoProductoNombre;
        }

        public void setTipoProductoNombre(String tipoProductoNombre) {
            this.tipoProductoNombre = tipoProductoNombre;
        }

        public LocalDate getFechaEntregaEstimada() {
            return fechaEntregaEstimada;
        }

        public void setFechaEntregaEstimada(LocalDate fechaEntregaEstimada) {
            this.fechaEntregaEstimada = fechaEntregaEstimada;
        }

        public long getDiasDiferencia() {
            return diasDiferencia;
        }

        public void setDiasDiferencia(long diasDiferencia) {
            this.diasDiferencia = diasDiferencia;
        }
    }

    public static class CategoriaMetricaDTO {
        private String categoria;
        private long totalPedidos;
        private double porcentaje;

        public CategoriaMetricaDTO() {
        }

        public CategoriaMetricaDTO(String categoria, long totalPedidos, double porcentaje) {
            this.categoria = categoria;
            this.totalPedidos = totalPedidos;
            this.porcentaje = porcentaje;
        }

        public String getCategoria() {
            return categoria;
        }

        public void setCategoria(String categoria) {
            this.categoria = categoria;
        }

        public long getTotalPedidos() {
            return totalPedidos;
        }

        public void setTotalPedidos(long totalPedidos) {
            this.totalPedidos = totalPedidos;
        }

        public double getPorcentaje() {
            return porcentaje;
        }

        public void setPorcentaje(double porcentaje) {
            this.porcentaje = porcentaje;
        }
    }

    public static class PedidoResumenDTO {
        private Long id;
        private String codigo;
        private String clienteNombre;
        private String categoriaNombre;
        private String tipoProductoNombre;
        private BigDecimal precio;
        private EstadoPedido estado;
        private LocalDate fechaInicio;
        private LocalDate fechaEstimadaEntrega;

        public PedidoResumenDTO() {
        }

        public PedidoResumenDTO(Long id, String codigo, String clienteNombre, String categoriaNombre,
                                String tipoProductoNombre, BigDecimal precio, EstadoPedido estado,
                                LocalDate fechaInicio, LocalDate fechaEstimadaEntrega) {
            this.id = id;
            this.codigo = codigo;
            this.clienteNombre = clienteNombre;
            this.categoriaNombre = categoriaNombre;
            this.tipoProductoNombre = tipoProductoNombre;
            this.precio = precio;
            this.estado = estado;
            this.fechaInicio = fechaInicio;
            this.fechaEstimadaEntrega = fechaEstimadaEntrega;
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

        public String getClienteNombre() {
            return clienteNombre;
        }

        public void setClienteNombre(String clienteNombre) {
            this.clienteNombre = clienteNombre;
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
    }

    public long getTotalPedidosEnProceso() {
        return totalPedidosEnProceso;
    }

    public void setTotalPedidosEnProceso(long totalPedidosEnProceso) {
        this.totalPedidosEnProceso = totalPedidosEnProceso;
        this.pedidosEnProceso = totalPedidosEnProceso;
    }

    public long getTotalPedidosListos() {
        return totalPedidosListos;
    }

    public void setTotalPedidosListos(long totalPedidosListos) {
        this.totalPedidosListos = totalPedidosListos;
        this.pedidosListos = totalPedidosListos;
    }

    public long getTotalPedidosMes() {
        return totalPedidosMes;
    }

    public void setTotalPedidosMes(long totalPedidosMes) {
        this.totalPedidosMes = totalPedidosMes;
        this.totalPedidos = totalPedidosMes;
    }

    public BigDecimal getIngresosMes() {
        return ingresosMes;
    }

    public void setIngresosMes(BigDecimal ingresosMes) {
        this.ingresosMes = ingresosMes;
        this.ingresosTotales = ingresosMes;
    }

    public long getTotalClientes() {
        return totalClientes;
    }

    public void setTotalClientes(long totalClientes) {
        this.totalClientes = totalClientes;
    }

    public List<PedidoAlertaDTO> getPedidosProximosAVencer() {
        return pedidosProximosAVencer;
    }

    public void setPedidosProximosAVencer(List<PedidoAlertaDTO> pedidosProximosAVencer) {
        this.pedidosProximosAVencer = pedidosProximosAVencer;
    }

    public List<PedidoAlertaDTO> getPedidosAtrasados() {
        return pedidosAtrasados;
    }

    public void setPedidosAtrasados(List<PedidoAlertaDTO> pedidosAtrasados) {
        this.pedidosAtrasados = pedidosAtrasados;
    }

    public List<CategoriaMetricaDTO> getDistribucionCategorias() {
        return distribucionCategorias;
    }

    public void setDistribucionCategorias(List<CategoriaMetricaDTO> distribucionCategorias) {
        this.distribucionCategorias = distribucionCategorias;
    }

    public long getTotalPedidos() {
        return totalPedidos;
    }

    public void setTotalPedidos(long totalPedidos) {
        this.totalPedidos = totalPedidos;
    }

    public long getPedidosEnProceso() {
        return pedidosEnProceso;
    }

    public void setPedidosEnProceso(long pedidosEnProceso) {
        this.pedidosEnProceso = pedidosEnProceso;
    }

    public long getPedidosListos() {
        return pedidosListos;
    }

    public void setPedidosListos(long pedidosListos) {
        this.pedidosListos = pedidosListos;
    }

    public long getPedidosEntregados() {
        return pedidosEntregados;
    }

    public void setPedidosEntregados(long pedidosEntregados) {
        this.pedidosEntregados = pedidosEntregados;
    }

    public BigDecimal getIngresosTotales() {
        return ingresosTotales;
    }

    public void setIngresosTotales(BigDecimal ingresosTotales) {
        this.ingresosTotales = ingresosTotales;
    }

    public List<PedidoResumenDTO> getPedidosRecientes() {
        return pedidosRecientes;
    }

    public void setPedidosRecientes(List<PedidoResumenDTO> pedidosRecientes) {
        this.pedidosRecientes = pedidosRecientes;
    }

    public List<PedidoResumenDTO> getProximasEntregas() {
        return proximasEntregas;
    }

    public void setProximasEntregas(List<PedidoResumenDTO> proximasEntregas) {
        this.proximasEntregas = proximasEntregas;
    }

    public Map<String, Long> getDistribucionEstados() {
        return distribucionEstados;
    }

    public void setDistribucionEstados(Map<String, Long> distribucionEstados) {
        this.distribucionEstados = distribucionEstados;
    }
}
