package com.eleostyle.api.modules.catalogo.service;

import com.eleostyle.api.common.exception.BusinessRuleException;
import com.eleostyle.api.common.exception.ResourceNotFoundException;
import com.eleostyle.api.modules.catalogo.dto.CategoriaDTO;
import com.eleostyle.api.modules.catalogo.dto.CreateCategoriaRequest;
import com.eleostyle.api.modules.catalogo.dto.CreateTipoProductoRequest;
import com.eleostyle.api.modules.catalogo.dto.TipoProductoDTO;
import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogoServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private TipoProductoRepository tipoProductoRepository;

    @InjectMocks
    private CatalogoService catalogoService;

    private Categoria categoria;
    private TipoProducto tipoProducto;

    @BeforeEach
    void setUp() {
        categoria = new Categoria(1L, "Disfraces", "Trajes especiales", true);
        tipoProducto = new TipoProducto(1L, categoria, "Disfraz Superhéroe", "Para adulto", true);
    }

    @Test
    @DisplayName("Debe listar solo categorías activas por defecto")
    void debeListarCategoriasActivas() {
        when(categoriaRepository.findByActivoTrue()).thenReturn(List.of(categoria));

        List<CategoriaDTO> categorias = catalogoService.listarCategorias(true);

        assertThat(categorias).hasSize(1);
        assertThat(categorias.get(0).getNombre()).isEqualTo("Disfraces");
        verify(categoriaRepository, times(1)).findByActivoTrue();
    }

    @Test
    @DisplayName("Debe crear categoría si no existe nombre repetido")
    void debeCrearCategoria() {
        CreateCategoriaRequest request = new CreateCategoriaRequest("Nueva Categoria", "Descripcion");

        when(categoriaRepository.existsByNombreIgnoreCase("Nueva Categoria")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> {
            Categoria c = inv.getArgument(0);
            c.setId(2L);
            return c;
        });

        CategoriaDTO creada = catalogoService.crearCategoria(request);

        assertThat(creada.getId()).isEqualTo(2L);
        assertThat(creada.getNombre()).isEqualTo("Nueva Categoria");
        verify(categoriaRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Debe realizar borrado lógico desactivando la categoría y sus tipos asociados")
    void debeDesactivarCategoriaYTipos() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(tipoProductoRepository.findByCategoriaId(1L)).thenReturn(List.of(tipoProducto));

        catalogoService.desactivarCategoria(1L);

        assertThat(categoria.getActivo()).isFalse();
        assertThat(tipoProducto.getActivo()).isFalse();
        verify(categoriaRepository, times(1)).save(categoria);
    }

    @Test
    @DisplayName("Debe crear tipo de producto asociado a categoría activa")
    void debeCrearTipoProducto() {
        CreateTipoProductoRequest request = new CreateTipoProductoRequest(1L, "Nuevo Tipo", "Detalle");

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(tipoProductoRepository.existsByCategoriaIdAndNombreIgnoreCase(1L, "Nuevo Tipo")).thenReturn(false);
        when(tipoProductoRepository.save(any(TipoProducto.class))).thenAnswer(inv -> {
            TipoProducto tp = inv.getArgument(0);
            tp.setId(5L);
            return tp;
        });

        TipoProductoDTO creado = catalogoService.crearTipoProducto(request);

        assertThat(creado.getId()).isEqualTo(5L);
        assertThat(creado.getCategoriaId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Debe rechazar creación de tipo de producto en categoría inactiva")
    void debeRechazarTipoEnCategoriaInactiva() {
        categoria.setActivo(false);
        CreateTipoProductoRequest request = new CreateTipoProductoRequest(1L, "Tipo Invalido", null);

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

        assertThatThrownBy(() -> catalogoService.crearTipoProducto(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("inactiva");
    }

    @Test
    @DisplayName("Debe realizar borrado lógico de tipo de producto")
    void debeDesactivarTipoProducto() {
        when(tipoProductoRepository.findById(1L)).thenReturn(Optional.of(tipoProducto));

        catalogoService.desactivarTipoProducto(1L);

        assertThat(tipoProducto.getActivo()).isFalse();
        verify(tipoProductoRepository, times(1)).save(tipoProducto);
    }
}
