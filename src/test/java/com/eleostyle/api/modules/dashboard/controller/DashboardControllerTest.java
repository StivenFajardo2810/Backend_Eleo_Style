package com.eleostyle.api.modules.dashboard.controller;

import com.eleostyle.api.common.exception.GlobalExceptionHandler;
import com.eleostyle.api.modules.dashboard.dto.CategoriaDistribucionDTO;
import com.eleostyle.api.modules.dashboard.dto.DashboardDTO;
import com.eleostyle.api.modules.dashboard.service.DashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private DashboardController dashboardController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(dashboardController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/dashboard - debe retornar métricas y KPIs consolidados")
    void debeRetornarDashboardMetricas() throws Exception {
        DashboardDTO dto = new DashboardDTO(
                7L, 3L, 15L,
                new BigDecimal("2250000.00"), 30L,
                new ArrayList<>(), new ArrayList<>(),
                List.of(new CategoriaDistribucionDTO(1L, "Vestidos", 12L))
        );

        when(dashboardService.obtenerMetricas()).thenReturn(dto);

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPedidosActivos").value(7))
                .andExpect(jsonPath("$.totalPedidosListos").value(3))
                .andExpect(jsonPath("$.totalPedidosEntregadosMes").value(15))
                .andExpect(jsonPath("$.ingresosMesActual").value(2250000.00))
                .andExpect(jsonPath("$.totalClientes").value(30))
                .andExpect(jsonPath("$.distribucionPorCategoria[0].categoriaNombre").value("Vestidos"));
    }
}
