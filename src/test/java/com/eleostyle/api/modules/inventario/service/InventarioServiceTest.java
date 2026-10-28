package com.eleostyle.api.modules.inventario.service;

import com.eleostyle.api.common.exception.BusinessRuleException;
import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import com.eleostyle.api.modules.inventario.dto.ActualizarStockRequest;
import com.eleostyle.api.modules.inventario.dto.CreatePrendaInventarioRequest;
import com.eleostyle.api.modules.inventario.dto.PrendaInventarioDTO;
import com.eleostyle.api.modules.inventario.entity.EstadoInventario;
import com.eleostyle.api.modules.inventario.entity.PrendaInventario;
import com.eleostyle.api.modules.inventario.repository.PrendaInventarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock private PrendaInventarioRepository repository;
    @Mock private CategoriaRepository categoriaRepository;
    @Mock private TipoProductoRepository tipoProductoRepository;
    @InjectMocks private InventarioService service;

    private Categoria categoria;
    private TipoProducto tipoProducto;

    @BeforeEach
    void setUp() {
        categoria = new Categoria(1L, "Vestidos", "Prendas de vestir", true);
        tipoProducto = new TipoProducto(2L, categoria, "Vestido de gala", "Vestido formal", true);
    }

    @Test
    @DisplayName("Debe crear una prenda de inventario con catálogo asociado")
    void debeCrearPrenda() {
        CreatePrendaInventarioRequest request = request(" REF-001 ", "Vestido azul", 3);
        when(repository.findByReferenciaIgnoreCase(" REF-001 ")).thenReturn(Optional.empty());
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(tipoProductoRepository.findById(2L)).thenReturn(Optional.of(tipoProducto));
        when(repository.save(any(PrendaInventario.class))).thenAnswer(invocation -> {
            PrendaInventario prenda = invocation.getArgument(0);
            return prenda;
        });

        PrendaInventarioDTO resultado = service.crear(request);

        assertThat(resultado.referencia()).isEqualTo("REF-001");
        assertThat(resultado.nombre()).isEqualTo("Vestido azul");
        assertThat(resultado.cantidad()).isEqualTo(3);
        assertThat(resultado.estado()).isEqualTo(EstadoInventario.DISPONIBLE);
        assertThat(resultado.categoriaId()).isEqualTo(1L);
        assertThat(resultado.tipoProductoId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("No debe permitir referencias repetidas")
    void noDebePermitirReferenciaRepetida() {
        CreatePrendaInventarioRequest request = request("REF-001", "Vestido azul", 1);
        PrendaInventario existente = new PrendaInventario();
        when(repository.findByReferenciaIgnoreCase("REF-001")).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.crear(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("REF-001");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Debe actualizar el stock y reactivar una prenda inactiva")
    void debeActualizarStock() {
        PrendaInventario prenda = crearPrendaBase();
        prenda.setEstado(EstadoInventario.INACTIVA);
        when(repository.findById(1L)).thenReturn(Optional.of(prenda));
        when(repository.save(any(PrendaInventario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ActualizarStockRequest request = new ActualizarStockRequest();
        request.setCantidad(8);

        PrendaInventarioDTO resultado = service.actualizarStock(1L, request);

        assertThat(resultado.cantidad()).isEqualTo(8);
        assertThat(resultado.estado()).isEqualTo(EstadoInventario.DISPONIBLE);
    }

    @Test
    @DisplayName("No debe modificar stock de una prenda vendida")
    void noDebeActualizarStockDePrendaVendida() {
        PrendaInventario prenda = crearPrendaBase();
        prenda.setEstado(EstadoInventario.VENDIDA);
        when(repository.findById(1L)).thenReturn(Optional.of(prenda));
        ActualizarStockRequest request = new ActualizarStockRequest();
        request.setCantidad(2);

        assertThatThrownBy(() -> service.actualizarStock(1L, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("vendida");
    }

    @Test
    @DisplayName("Debe filtrar por término y estado")
    void debeFiltrarInventario() {
        PrendaInventario prenda = crearPrendaBase();
        prenda.setEstado(EstadoInventario.DISPONIBLE);
        when(repository.findByNombreContainingIgnoreCaseOrReferenciaContainingIgnoreCase("vestido", "vestido"))
                .thenReturn(List.of(prenda));

        List<PrendaInventarioDTO> resultado = service.listar(EstadoInventario.DISPONIBLE, "vestido");

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).estado()).isEqualTo(EstadoInventario.DISPONIBLE);
    }

    private CreatePrendaInventarioRequest request(String referencia, String nombre, int cantidad) {
        CreatePrendaInventarioRequest request = new CreatePrendaInventarioRequest();
        request.setReferencia(referencia);
        request.setNombre(nombre);
        request.setCategoriaId(1L);
        request.setTipoProductoId(2L);
        request.setTalla("M");
        request.setColor("Azul");
        request.setCantidad(cantidad);
        request.setPrecioVenta(new BigDecimal("250000.00"));
        return request;
    }

    private PrendaInventario crearPrendaBase() {
        PrendaInventario prenda = new PrendaInventario();
        prenda.setReferencia("REF-001");
        prenda.setNombre("Vestido azul");
        prenda.setCantidad(3);
        prenda.setPrecioVenta(new BigDecimal("250000.00"));
        prenda.setEstado(EstadoInventario.DISPONIBLE);
        return prenda;
    }
}
