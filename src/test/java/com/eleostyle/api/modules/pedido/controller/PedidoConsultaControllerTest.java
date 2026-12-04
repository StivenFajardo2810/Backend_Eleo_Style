package com.eleostyle.api.modules.pedido.controller;

import com.eleostyle.api.modules.cliente.dto.ClienteDTO;
import com.eleostyle.api.modules.pedido.dto.ConsultaClienteDTO;
import com.eleostyle.api.modules.pedido.dto.PedidoSeguimientoDTO;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.service.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PedidoConsultaControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PedidoService pedidoService;

    @BeforeEach
    void setUp() {
        PedidoController controller = new PedidoController(pedidoService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void shouldReturnClientOrdersWhenConsultedByPhoneOrEmail() throws Exception {
        ClienteDTO clienteDTO = new ClienteDTO(
                1L,
                "María Valentina Gómez",
                "3101234567",
                "maria@ejemplo.com",
                "Calle 10 # 4-20",
                "Cliente frecuente",
                LocalDateTime.now(),
                1);

        PedidoSeguimientoDTO pedidoDTO = new PedidoSeguimientoDTO();
        pedidoDTO.setId(10L);
        pedidoDTO.setCodigo("PED-0001");
        pedidoDTO.setCategoriaNombre("Alta Costura");
        pedidoDTO.setTipoProductoNombre("Vestido de Novia");
        pedidoDTO.setEstado(EstadoPedido.EN_PROCESO);
        pedidoDTO.setPrecio(new BigDecimal("1500000.00"));
        pedidoDTO.setFechaInicio(LocalDate.now());
        pedidoDTO.setFechaEstimadaEntrega(LocalDate.now().plusDays(3));
        pedidoDTO.setDiasRestantes(3L);
        pedidoDTO.setProximoATerminar(true);
        pedidoDTO.setVencido(false);

        ConsultaClienteDTO responseDTO = new ConsultaClienteDTO(
                clienteDTO,
                List.of(pedidoDTO),
                1,
                1,
                0,
                0);

        when(pedidoService.consultarPedidosPorContacto(eq("3101234567"))).thenReturn(responseDTO);

        mockMvc.perform(get("/api/pedidos/consulta-publica")
                .param("contacto", "3101234567")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cliente.nombre").value("María Valentina Gómez"))
                .andExpect(jsonPath("$.cliente.telefono").value("3101234567"))
                .andExpect(jsonPath("$.totalPedidos").value(1))
                .andExpect(jsonPath("$.pendientes").value(1))
                .andExpect(jsonPath("$.proximosATerminar").value(1))
                .andExpect(jsonPath("$.pedidos[0].codigo").value("PED-0001"))
                .andExpect(jsonPath("$.pedidos[0].proximoATerminar").value(true));
    }
}
