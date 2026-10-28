package com.eleostyle.api.modules.dashboard.service;

import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import com.eleostyle.api.modules.dashboard.dto.DashboardDTO;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.Pedido;
import com.eleostyle.api.modules.pedido.repository.PedidoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    @DisplayName("Debe consolidar KPIs y métricas del dashboard correctamente")
    void debeObtenerMetricasCorrectamente() {
        when(pedidoRepository.countByEstado(EstadoPedido.EN_PROCESO)).thenReturn(5L);
        when(pedidoRepository.countByEstado(EstadoPedido.LISTO_PARA_ENTREGAR)).thenReturn(2L);
        when(pedidoRepository.countByEstadoAndFechaEntregaRealBetween(eq(EstadoPedido.ENTREGADO), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(10L);
        when(pedidoRepository.sumPrecioByEstadoAndFechaEntregaRealBetween(eq(EstadoPedido.ENTREGADO), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("1500000.00"));
        when(clienteRepository.count()).thenReturn(25L);

        List<Pedido> proximos = new ArrayList<>();
        when(pedidoRepository.findByFechaEstimadaEntregaBetweenAndEstadoNot(any(LocalDate.class), any(LocalDate.class), eq(EstadoPedido.ENTREGADO)))
                .thenReturn(proximos);

        List<Pedido> atrasados = new ArrayList<>();
        when(pedidoRepository.findByFechaEstimadaEntregaBeforeAndEstadoNot(any(LocalDate.class), eq(EstadoPedido.ENTREGADO)))
                .thenReturn(atrasados);

        List<Object[]> distribucionMock = new ArrayList<>();
        distribucionMock.add(new Object[]{1L, "Vestidos", 8L});
        distribucionMock.add(new Object[]{2L, "Pantalones", 4L});
        when(pedidoRepository.findDistribucionPorCategoriaRaw()).thenReturn(distribucionMock);

        DashboardDTO resultado = dashboardService.obtenerMetricas();

        assertNotNull(resultado);
        assertEquals(5L, resultado.getTotalPedidosActivos());
        assertEquals(2L, resultado.getTotalPedidosListos());
        assertEquals(10L, resultado.getTotalPedidosEntregadosMes());
        assertEquals(new BigDecimal("1500000.00"), resultado.getIngresosMesActual());
        assertEquals(25L, resultado.getTotalClientes());
        assertEquals(2, resultado.getDistribucionPorCategoria().size());
        assertEquals("Vestidos", resultado.getDistribucionPorCategoria().get(0).getCategoriaNombre());
        assertEquals(8L, resultado.getDistribucionPorCategoria().get(0).getTotalPedidos());
    }
}
