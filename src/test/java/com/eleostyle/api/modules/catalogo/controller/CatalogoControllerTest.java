package com.eleostyle.api.modules.catalogo.controller;

import com.eleostyle.api.common.exception.GlobalExceptionHandler;
import com.eleostyle.api.modules.catalogo.dto.CategoriaDTO;
import com.eleostyle.api.modules.catalogo.dto.CreateCategoriaRequest;
import com.eleostyle.api.modules.catalogo.dto.CreateTipoProductoRequest;
import com.eleostyle.api.modules.catalogo.dto.TipoProductoDTO;
import com.eleostyle.api.modules.catalogo.service.CatalogoService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CatalogoControllerTest {

    private MockMvc mockMvcCategoria;
    private MockMvc mockMvcTipoProducto;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private CatalogoService catalogoService;

    @InjectMocks
    private CategoriaController categoriaController;

    @InjectMocks
    private TipoProductoController tipoProductoController;

    @BeforeEach
    void setUp() {
        mockMvcCategoria = MockMvcBuilders.standaloneSetup(categoriaController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvcTipoProducto = MockMvcBuilders.standaloneSetup(tipoProductoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/categorias - listar categorias")
    void debeListarCategorias() throws Exception {
        CategoriaDTO cat = new CategoriaDTO(1L, "Vestidos", "De fiesta", true, List.of());
        when(catalogoService.listarCategorias(true)).thenReturn(List.of(cat));

        mockMvcCategoria.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Vestidos"));
    }

    @Test
    @DisplayName("POST /api/categorias - crear categoría")
    void debeCrearCategoria() throws Exception {
        CreateCategoriaRequest request = new CreateCategoriaRequest("Vestidos", "De fiesta");
        CategoriaDTO cat = new CategoriaDTO(1L, "Vestidos", "De fiesta", true, null);

        when(catalogoService.crearCategoria(any(CreateCategoriaRequest.class))).thenReturn(cat);

        mockMvcCategoria.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("DELETE /api/categorias/1 - borrado logico retorna 204")
    void debeDesactivarCategoria() throws Exception {
        doNothing().when(catalogoService).desactivarCategoria(1L);

        mockMvcCategoria.perform(delete("/api/categorias/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/tipos-producto - listar filtrando por categoria")
    void debeListarTiposPorCategoria() throws Exception {
        TipoProductoDTO tipo = new TipoProductoDTO(1L, 1L, "Vestidos", "Vestido Noche", "Largo", true);
        when(catalogoService.listarTiposProducto(eq(1L), eq(true))).thenReturn(List.of(tipo));

        mockMvcTipoProducto.perform(get("/api/tipos-producto?categoriaId=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Vestido Noche"));
    }

    @Test
    @DisplayName("POST /api/tipos-producto - crear tipo de producto")
    void debeCrearTipoProducto() throws Exception {
        CreateTipoProductoRequest request = new CreateTipoProductoRequest(1L, "Vestido Noche", "Largo");
        TipoProductoDTO tipo = new TipoProductoDTO(1L, 1L, "Vestidos", "Vestido Noche", "Largo", true);

        when(catalogoService.crearTipoProducto(any(CreateTipoProductoRequest.class))).thenReturn(tipo);

        mockMvcTipoProducto.perform(post("/api/tipos-producto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Vestido Noche"));
    }

    @Test
    @DisplayName("DELETE /api/tipos-producto/1 - borrado logico retorna 204")
    void debeDesactivarTipoProducto() throws Exception {
        doNothing().when(catalogoService).desactivarTipoProducto(1L);

        mockMvcTipoProducto.perform(delete("/api/tipos-producto/1"))
                .andExpect(status().isNoContent());
    }
}
