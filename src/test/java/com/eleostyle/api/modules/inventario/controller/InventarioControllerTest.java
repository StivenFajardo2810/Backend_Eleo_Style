package com.eleostyle.api.modules.inventario.controller;

import com.eleostyle.api.common.exception.GlobalExceptionHandler;
import com.eleostyle.api.modules.inventario.dto.CreatePrendaInventarioRequest;
import com.eleostyle.api.modules.inventario.dto.PrendaInventarioDTO;
import com.eleostyle.api.modules.inventario.entity.EstadoInventario;
import com.eleostyle.api.modules.inventario.service.InventarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class InventarioControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Mock private InventarioService service;
    @InjectMocks private InventarioController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void debeListarInventario() throws Exception {
        when(service.listar(null, null)).thenReturn(List.of(dto()));

        mockMvc.perform(get("/api/inventario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].referencia").value("REF-001"))
                .andExpect(jsonPath("$[0].cantidad").value(3))
                .andExpect(jsonPath("$[0].estado").value("DISPONIBLE"));
    }

    @Test
    void debeCrearPrenda() throws Exception {
        CreatePrendaInventarioRequest request = new CreatePrendaInventarioRequest();
        request.setReferencia("REF-001");
        request.setNombre("Vestido azul");
        request.setCantidad(3);
        request.setPrecioVenta(new BigDecimal("250000.00"));
        when(service.crear(any(CreatePrendaInventarioRequest.class))).thenReturn(dto());

        mockMvc.perform(post("/api/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Vestido azul"));
    }

    @Test
    void debeDesactivarPrenda() throws Exception {
        doNothing().when(service).desactivar(1L);

        mockMvc.perform(delete("/api/inventario/1"))
                .andExpect(status().isNoContent());

        verify(service).desactivar(1L);
    }

    private PrendaInventarioDTO dto() {
        return new PrendaInventarioDTO(1L, "REF-001", "Vestido azul", null, null,
                null, null, "M", "Azul", 3, new BigDecimal("250000.00"),
                EstadoInventario.DISPONIBLE, null, null, null);
    }
}
