package com.eleostyle.api.modules.dashboard.dto;

import com.eleostyle.api.modules.pedido.dto.PedidoResumenDTO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "Métricas e indicadores clave de negocio (KPIs) del taller de confección")
public class DashboardDTO {

    @Schema(description = "Total de pedidos actualmente en confección (EN_PROCESO)", example = "8")
    private long totalPedidosActivos;

    @Schema(description = "Total de pedidos terminados esperando entrega (LISTO_PARA_ENTREGAR)", example = "3")
    private long totalPedidosListos;

    @Schema(description = "Total de pedidos entregados exitosamente en el mes en curso", example = "12")
    private long totalPedidosEntregadosMes;

    @Schema(description = "Suma total de ingresos por pedidos entregados en el mes en curso", example = "1850000.00")
    private BigDecimal ingresosMesActual;

    @Schema(description = "Total de clientes registrados en el sistema", example = "45")
    private long totalClientes;

    @Schema(description = "Lista de pedidos no entregados con fecha estimada en los próximos 7 días")
    private List<PedidoResumenDTO> pedidosProximosAEntregar = new ArrayList<>();

    @Schema(description = "Lista de pedidos no entregados con fecha estimada ya vencida")
    private List<PedidoResumenDTO> pedidosAtrasados = new ArrayList<>();

    @Schema(description = "Distribución y conteo de pedidos por categoría de prenda")
    private List<CategoriaDistribucionDTO> distribucionPorCategoria = new ArrayList<>();

    public DashboardDTO() {
    }

    public DashboardDTO(long totalPedidosActivos, long totalPedidosListos, long totalPedidosEntregadosMes,
                        BigDecimal ingresosMesActual, long totalClientes,
                        List<PedidoResumenDTO> pedidosProximosAEntregar,
                        List<PedidoResumenDTO> pedidosAtrasados,
                        List<CategoriaDistribucionDTO> distribucionPorCategoria) {
        this.totalPedidosActivos = totalPedidosActivos;
        this.totalPedidosListos = totalPedidosListos;
        this.totalPedidosEntregadosMes = totalPedidosEntregadosMes;
        this.ingresosMesActual = ingresosMesActual != null ? ingresosMesActual : BigDecimal.ZERO;
        this.totalClientes = totalClientes;
        this.pedidosProximosAEntregar = pedidosProximosAEntregar != null ? pedidosProximosAEntregar : new ArrayList<>();
        this.pedidosAtrasados = pedidosAtrasados != null ? pedidosAtrasados : new ArrayList<>();
        this.distribucionPorCategoria = distribucionPorCategoria != null ? distribucionPorCategoria : new ArrayList<>();
    }

    public long getTotalPedidosActivos() {
        return totalPedidosActivos;
    }

    public void setTotalPedidosActivos(long totalPedidosActivos) {
        this.totalPedidosActivos = totalPedidosActivos;
    }

    public long getTotalPedidosListos() {
        return totalPedidosListos;
    }

    public void setTotalPedidosListos(long totalPedidosListos) {
        this.totalPedidosListos = totalPedidosListos;
    }

    public long getTotalPedidosEntregadosMes() {
        return totalPedidosEntregadosMes;
    }

    public void setTotalPedidosEntregadosMes(long totalPedidosEntregadosMes) {
        this.totalPedidosEntregadosMes = totalPedidosEntregadosMes;
    }

    public BigDecimal getIngresosMesActual() {
        return ingresosMesActual;
    }

    public void setIngresosMesActual(BigDecimal ingresosMesActual) {
        this.ingresosMesActual = ingresosMesActual;
    }

    public long getTotalClientes() {
        return totalClientes;
    }

    public void setTotalClientes(long totalClientes) {
        this.totalClientes = totalClientes;
    }

    public List<PedidoResumenDTO> getPedidosProximosAEntregar() {
        return pedidosProximosAEntregar;
    }

    public void setPedidosProximosAEntregar(List<PedidoResumenDTO> pedidosProximosAEntregar) {
        this.pedidosProximosAEntregar = pedidosProximosAEntregar != null ? pedidosProximosAEntregar : new ArrayList<>();
    }

    public List<PedidoResumenDTO> getPedidosAtrasados() {
        return pedidosAtrasados;
    }

    public void setPedidosAtrasados(List<PedidoResumenDTO> pedidosAtrasados) {
        this.pedidosAtrasados = pedidosAtrasados != null ? pedidosAtrasados : new ArrayList<>();
    }

    public List<CategoriaDistribucionDTO> getDistribucionPorCategoria() {
        return distribucionPorCategoria;
    }

    public void setDistribucionPorCategoria(List<CategoriaDistribucionDTO> distribucionPorCategoria) {
        this.distribucionPorCategoria = distribucionPorCategoria != null ? distribucionPorCategoria : new ArrayList<>();
    }
}
