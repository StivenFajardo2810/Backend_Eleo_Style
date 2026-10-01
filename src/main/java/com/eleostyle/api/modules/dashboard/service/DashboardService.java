package com.eleostyle.api.modules.dashboard.service;

import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import com.eleostyle.api.modules.dashboard.dto.CategoriaDistribucionDTO;
import com.eleostyle.api.modules.dashboard.dto.DashboardDTO;
import com.eleostyle.api.modules.pedido.dto.PedidoResumenDTO;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;

    public DashboardService(PedidoRepository pedidoRepository,
                            ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public DashboardDTO obtenerMetricas() {
        LocalDate hoy = LocalDate.now();
        LocalDate primerDiaMes = hoy.withDayOfMonth(1);
        LocalDate ultimoDiaMes = hoy.withDayOfMonth(hoy.lengthOfMonth());
        LocalDate enSieteDias = hoy.plusDays(7);

        long totalActivos = pedidoRepository.countByEstado(EstadoPedido.EN_PROCESO);
        long totalListos = pedidoRepository.countByEstado(EstadoPedido.LISTO_PARA_ENTREGAR);
        long totalEntregadosMes = pedidoRepository.countByEstadoAndFechaEntregaRealBetween(
                EstadoPedido.ENTREGADO, primerDiaMes, ultimoDiaMes
        );

        BigDecimal ingresosMes = pedidoRepository.sumPrecioByEstadoAndFechaEntregaRealBetween(
                EstadoPedido.ENTREGADO, primerDiaMes, ultimoDiaMes
        );
        if (ingresosMes == null) {
            ingresosMes = BigDecimal.ZERO;
        }

        long totalClientes = clienteRepository.count();

        List<PedidoResumenDTO> proximosAEntregar = pedidoRepository
                .findByFechaEstimadaEntregaBetweenAndEstadoNot(hoy, enSieteDias, EstadoPedido.ENTREGADO)
                .stream()
                .map(PedidoResumenDTO::fromEntity)
                .toList();

        List<PedidoResumenDTO> atrasados = pedidoRepository
                .findByFechaEstimadaEntregaBeforeAndEstadoNot(hoy, EstadoPedido.ENTREGADO)
                .stream()
                .map(PedidoResumenDTO::fromEntity)
                .toList();

        List<Object[]> rawDistribucion = pedidoRepository.findDistribucionPorCategoriaRaw();
        List<CategoriaDistribucionDTO> distribucion = new ArrayList<>();
        if (rawDistribucion != null) {
            for (Object[] row : rawDistribucion) {
                Long catId = (Long) row[0];
                String catNombre = (String) row[1];
                long count = row[2] instanceof Number ? ((Number) row[2]).longValue() : 0L;
                distribucion.add(new CategoriaDistribucionDTO(catId, catNombre, count));
            }
        }

        return new DashboardDTO(
                totalActivos,
                totalListos,
                totalEntregadosMes,
                ingresosMes,
                totalClientes,
                proximosAEntregar,
                atrasados,
                distribucion
        );
    }
}
