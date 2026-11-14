package com.eleostyle.api.modules.dashboard.service;

import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import com.eleostyle.api.modules.dashboard.dto.DashboardDTO;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.Pedido;
import com.eleostyle.api.modules.pedido.repository.PedidoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final CategoriaRepository categoriaRepository;

    public DashboardService(PedidoRepository pedidoRepository,
                            ClienteRepository clienteRepository,
                            CategoriaRepository categoriaRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public DashboardDTO obtenerMetricas() {
        DashboardDTO dto = new DashboardDTO();

        long totalPedidos = pedidoRepository.count();
        long enProceso = pedidoRepository.countByEstado(EstadoPedido.EN_PROCESO);
        long listos = pedidoRepository.countByEstado(EstadoPedido.LISTO_PARA_ENTREGAR);
        long entregados = pedidoRepository.countByEstado(EstadoPedido.ENTREGADO);
        long totalClientes = clienteRepository.count();

        dto.setTotalPedidosEnProceso(enProceso);
        dto.setTotalPedidosListos(listos);
        dto.setTotalPedidosMes(totalPedidos);
        dto.setTotalClientes(totalClientes);
        dto.setTotalPedidos(totalPedidos);
        dto.setPedidosEnProceso(enProceso);
        dto.setPedidosListos(listos);
        dto.setPedidosEntregados(entregados);

        // Ingresos
        List<Pedido> todosPedidos = pedidoRepository.findAll();
        BigDecimal totalIngresos = todosPedidos.stream()
                .map(p -> p.getPrecio() != null ? p.getPrecio() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setIngresosMes(totalIngresos);
        dto.setIngresosTotales(totalIngresos);

        // Próximos a vencer y Atrasados
        LocalDate hoy = LocalDate.now();
        List<DashboardDTO.PedidoAlertaDTO> proximosAlerta = new ArrayList<>();
        List<DashboardDTO.PedidoAlertaDTO> atrasadosAlerta = new ArrayList<>();

        for (Pedido p : todosPedidos) {
            if (p.getEstado() != EstadoPedido.ENTREGADO && p.getFechaEstimadaEntrega() != null) {
                long diff = ChronoUnit.DAYS.between(hoy, p.getFechaEstimadaEntrega());
                String cliNombre = p.getCliente() != null ? p.getCliente().getNombre() : "N/A";
                String tipoNombre = p.getTipoProducto() != null ? p.getTipoProducto().getNombre() : "N/A";

                DashboardDTO.PedidoAlertaDTO alerta = new DashboardDTO.PedidoAlertaDTO(
                        p.getId(), p.getCodigo(), cliNombre, tipoNombre, p.getFechaEstimadaEntrega(), diff
                );

                if (diff < 0) {
                    atrasadosAlerta.add(alerta);
                } else if (diff <= 7) {
                    proximosAlerta.add(alerta);
                }
            }
        }
        dto.setPedidosProximosAVencer(proximosAlerta);
        dto.setPedidosAtrasados(atrasadosAlerta);

        // Distribución por categorías
        List<Categoria> categorias = categoriaRepository.findAll();
        List<DashboardDTO.CategoriaMetricaDTO> distCategorias = new ArrayList<>();
        for (Categoria c : categorias) {
            long count = todosPedidos.stream()
                    .filter(p -> p.getCategoria() != null && c.getId().equals(p.getCategoria().getId()))
                    .count();
            double pct = totalPedidos > 0 ? (count * 100.0 / totalPedidos) : 0.0;
            distCategorias.add(new DashboardDTO.CategoriaMetricaDTO(c.getNombre(), count, Math.round(pct * 10.0) / 10.0));
        }
        dto.setDistribucionCategorias(distCategorias);

        // Distribución por estado (Map)
        Map<String, Long> distribucion = new HashMap<>();
        distribucion.put("EN_PROCESO", enProceso);
        distribucion.put("LISTO_PARA_ENTREGAR", listos);
        distribucion.put("ENTREGADO", entregados);
        dto.setDistribucionEstados(distribucion);

        // Pedidos recientes
        List<Pedido> recientes = pedidoRepository.findAll(
                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "id"))
        ).getContent();
        dto.setPedidosRecientes(recientes.stream().map(this::mapToResumen).collect(Collectors.toList()));

        return dto;
    }

    private DashboardDTO.PedidoResumenDTO mapToResumen(Pedido p) {
        String clienteNombre = p.getCliente() != null ? p.getCliente().getNombre() : "N/A";
        String catNombre = p.getCategoria() != null ? p.getCategoria().getNombre() : "N/A";
        String tipoNombre = p.getTipoProducto() != null ? p.getTipoProducto().getNombre() : "N/A";

        return new DashboardDTO.PedidoResumenDTO(
                p.getId(),
                p.getCodigo(),
                clienteNombre,
                catNombre,
                tipoNombre,
                p.getPrecio(),
                p.getEstado(),
                p.getFechaInicio(),
                p.getFechaEstimadaEntrega()
        );
    }
}
