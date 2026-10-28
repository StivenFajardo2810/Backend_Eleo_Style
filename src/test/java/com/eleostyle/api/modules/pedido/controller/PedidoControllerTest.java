package com.eleostyle.api.modules.pedido.controller;

import com.eleostyle.api.common.dto.PageResponse;
import com.eleostyle.api.common.exception.GlobalExceptionHandler;
import com.eleostyle.api.modules.medida.dto.CreateMedidaRequest;
import com.eleostyle.api.modules.medida.dto.MedidaDTO;
import com.eleostyle.api.modules.pedido.dto.*;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.service.PedidoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private PedidoService pedidoService;

    @InjectMocks
    private PedidoController pedidoController;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(pedidoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/pedidos - debe retornar búsqueda paginada")
    void debeBuscarPedidosPaginados() throws Exception {
        PedidoResumenDTO resumen = new PedidoResumenDTO(
                1L, "PED-2026-0001", 1L, "María Gómez", "3001234567",
                1L, "Vestidos", 1L, "Vestido Fiesta",
                LocalDate.now(), LocalDate.now().plusDays(10), null,
                new BigDecimal("150000.00"), EstadoPedido.EN_PROCESO, 2
        );

        PageResponse<PedidoResumenDTO> pageResponse = new PageResponse<>(
                List.of(resumen), 0, 10, 1, 1, true, true
        );

        when(pedidoService.buscarPaginado(any(), any(), any(), any(), anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/pedidos?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].codigo").value("PED-2026-0001"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} - debe retornar el detalle de un pedido")
    void debeObtenerPedidoPorId() throws Exception {
        PedidoDTO dto = new PedidoDTO(
                1L, "PED-2026-0001", null, null, null,
                LocalDate.now(), LocalDate.now().plusDays(10), null,
                new BigDecimal("150000.00"), "Vestido",
                EstadoPedido.EN_PROCESO, "Notas",
                LocalDateTime.now(), LocalDateTime.now(),
                new ArrayList<>(), new ArrayList<>()
        );

        when(pedidoService.obtenerPorId(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/pedidos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.codigo").value("PED-2026-0001"));
    }

    @Test
    @DisplayName("POST /api/pedidos - debe crear pedido con 201 Created")
    void debeCrearPedidoExitosamente() throws Exception {
        CreatePedidoRequest request = new CreatePedidoRequest(
                1L, 1L, 1L,
                LocalDate.now(), LocalDate.now().plusDays(10),
                new BigDecimal("150000.00"), "Vestido de fiesta",
                "Nota", null
        );

        PedidoDTO dto = new PedidoDTO(
                1L, "PED-2026-0001", null, null, null,
                request.getFechaInicio(), request.getFechaEstimadaEntrega(), null,
                request.getPrecio(), request.getDescripcion(),
                EstadoPedido.EN_PROCESO, request.getNotas(),
                LocalDateTime.now(), LocalDateTime.now(),
                new ArrayList<>(), new ArrayList<>()
        );

        when(pedidoService.crear(any(CreatePedidoRequest.class), any())).thenReturn(dto);

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.codigo").value("PED-2026-0001"));
    }

    @Test
    @DisplayName("POST /api/pedidos - debe responder 400 Bad Request ante payload inválido")
    void debeRechazarCreacionConPayloadInvalido() throws Exception {
        CreatePedidoRequest requestInvalido = new CreatePedidoRequest(
                null, null, null, null, null, null, "", null, null
        );

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors").isMap());
    }

    @Test
    @DisplayName("PATCH /api/pedidos/{id}/estado - debe cambiar estado correctamente")
    void debeCambiarEstadoDePedido() throws Exception {
        CambiarEstadoPedidoRequest request = new CambiarEstadoPedidoRequest(
                EstadoPedido.LISTO_PARA_ENTREGAR, "Confección lista"
        );

        PedidoDTO dto = new PedidoDTO(
                1L, "PED-2026-0001", null, null, null,
                LocalDate.now(), LocalDate.now().plusDays(10), null,
                new BigDecimal("150000.00"), "Vestido",
                EstadoPedido.LISTO_PARA_ENTREGAR, null,
                LocalDateTime.now(), LocalDateTime.now(),
                new ArrayList<>(), new ArrayList<>()
        );

        when(pedidoService.cambiarEstado(eq(1L), any(CambiarEstadoPedidoRequest.class), any()))
                .thenReturn(dto);

        mockMvc.perform(patch("/api/pedidos/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("LISTO_PARA_ENTREGAR"));
    }

    @Test
    @DisplayName("POST /api/pedidos/{id}/medidas - debe agregar medida al pedido")
    void debeAgregarMedida() throws Exception {
        CreateMedidaRequest request = new CreateMedidaRequest("Busto", new BigDecimal("92.0"), "cm");
        MedidaDTO response = new MedidaDTO(1L, "Busto", new BigDecimal("92.0"), "cm");

        when(pedidoService.agregarMedida(eq(1L), any(CreateMedidaRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/pedidos/1/medidas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreMedida").value("Busto"))
                .andExpect(jsonPath("$.valor").value(92.0));
    }

    @Test
    @DisplayName("DELETE /api/pedidos/{id} - debe retornar 204 No Content")
    void debeEliminarPedido() throws Exception {
        doNothing().when(pedidoService).eliminar(1L);

        mockMvc.perform(delete("/api/pedidos/1"))
                .andExpect(status().isNoContent());
    }
}
