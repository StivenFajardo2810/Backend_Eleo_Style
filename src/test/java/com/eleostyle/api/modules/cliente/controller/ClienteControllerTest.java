package com.eleostyle.api.modules.cliente.controller;

import com.eleostyle.api.common.dto.PageResponse;
import com.eleostyle.api.common.exception.GlobalExceptionHandler;
import com.eleostyle.api.modules.cliente.dto.ClienteDTO;
import com.eleostyle.api.modules.cliente.dto.CreateClienteRequest;
import com.eleostyle.api.modules.cliente.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ClienteControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private ClienteController clienteController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(clienteController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/clientes - debe retornar lista de clientes")
    void debeListarClientes() throws Exception {
        ClienteDTO cliente = new ClienteDTO(1L, "Juan Perez", "3110000000", "juan@test.com", "Dir", "Obs", LocalDateTime.now(), 0);
        when(clienteService.listarTodos()).thenReturn(List.of(cliente));

        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nombre").value("Juan Perez"));
    }

    @Test
    @DisplayName("POST /api/clientes - debe crear cliente con datos válidos")
    void debeCrearClienteConDatosValidos() throws Exception {
        CreateClienteRequest request = new CreateClienteRequest("Juan Perez", "3110000000", "juan@test.com", "Calle 1", "Nota");
        ClienteDTO response = new ClienteDTO(1L, "Juan Perez", "3110000000", "juan@test.com", "Calle 1", "Nota", LocalDateTime.now(), 0);

        when(clienteService.crear(any(CreateClienteRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Juan Perez"));
    }

    @Test
    @DisplayName("POST /api/clientes - debe rechazar si faltan campos obligatorios")
    void debeRechazarCreacionConDatosInvalidos() throws Exception {
        CreateClienteRequest request = new CreateClienteRequest("", "", "email-invalido", null, null);

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors").isMap());
    }

    @Test
    @DisplayName("GET /api/clientes/buscar - debe retornar resultados paginados")
    void debeBuscarClientesPaginados() throws Exception {
        PageResponse<ClienteDTO> pageResponse = new PageResponse<>(
                List.of(new ClienteDTO(1L, "Juan Perez", "3110000000", "juan@test.com", "Dir", "Obs", LocalDateTime.now(), 0)),
                0,
                10,
                1,
                1,
                true,
                true
        );

        when(clienteService.buscarPaginado(anyString(), anyInt(), anyInt())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/clientes/buscar?termino=Juan&page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));
    }
}
