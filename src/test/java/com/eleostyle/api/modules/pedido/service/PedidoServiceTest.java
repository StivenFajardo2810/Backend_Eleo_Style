package com.eleostyle.api.modules.pedido.service;

import com.eleostyle.api.common.exception.BusinessRuleException;
import com.eleostyle.api.common.exception.ResourceNotFoundException;
import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import com.eleostyle.api.modules.cliente.entity.Cliente;
import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import com.eleostyle.api.modules.medida.dto.CreateMedidaRequest;
import com.eleostyle.api.modules.medida.dto.MedidaDTO;
import com.eleostyle.api.modules.medida.entity.MedidaPedido;
import com.eleostyle.api.modules.medida.repository.MedidaPedidoRepository;
import com.eleostyle.api.modules.pedido.dto.CambiarEstadoPedidoRequest;
import com.eleostyle.api.modules.pedido.dto.CreatePedidoRequest;
import com.eleostyle.api.modules.pedido.dto.PedidoDTO;
import com.eleostyle.api.modules.pedido.dto.UpdatePedidoRequest;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.HistorialEstado;
import com.eleostyle.api.modules.pedido.entity.Pedido;
import com.eleostyle.api.modules.pedido.repository.HistorialEstadoRepository;
import com.eleostyle.api.modules.pedido.repository.PedidoRepository;
import com.eleostyle.api.modules.usuario.entity.Usuario;
import com.eleostyle.api.modules.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private TipoProductoRepository tipoProductoRepository;

    @Mock
    private MedidaPedidoRepository medidaPedidoRepository;

    @Mock
    private HistorialEstadoRepository historialEstadoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PedidoService pedidoService;

    private Cliente cliente;
    private Categoria categoria;
    private TipoProducto tipoProducto;
    private Pedido pedido;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("María Gómez");
        cliente.setEmail("maria@test.com");
        cliente.setTelefono("3001234567");

        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Vestidos");
        categoria.setActivo(true);

        tipoProducto = new TipoProducto();
        tipoProducto.setId(1L);
        tipoProducto.setNombre("Vestido de Fiesta");
        tipoProducto.setCategoria(categoria);
        tipoProducto.setActivo(true);

        pedido = new Pedido();
        pedido.setId(1L);
        pedido.setCodigo("PED-2026-0001");
        pedido.setCliente(cliente);
        pedido.setCategoria(categoria);
        pedido.setTipoProducto(tipoProducto);
        pedido.setFechaInicio(LocalDate.now());
        pedido.setFechaEstimadaEntrega(LocalDate.now().plusDays(10));
        pedido.setPrecio(new BigDecimal("150000.00"));
        pedido.setDescripcion("Vestido en seda");
        pedido.setEstado(EstadoPedido.EN_PROCESO);
        pedido.setMedidas(new ArrayList<>());
        pedido.setHistorialEstados(new ArrayList<>());
    }

    @Test
    @DisplayName("Debe crear pedido exitosamente con código determinista y registrar historial inicial")
    void crearPedido_Exitoso() {
        CreatePedidoRequest request = new CreatePedidoRequest(
                1L, 1L, 1L,
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                new BigDecimal("150000.00"),
                "Vestido en seda",
                "Nota",
                List.of(new CreateMedidaRequest("Busto", new BigDecimal("90.0"), "cm"))
        );

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(tipoProductoRepository.findById(1L)).thenReturn(Optional.of(tipoProducto));
        when(pedidoRepository.count()).thenReturn(0L);
        when(pedidoRepository.existsByCodigo(anyString())).thenReturn(false);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> {
            Pedido p = i.getArgument(0);
            p.setId(1L);
            return p;
        });

        PedidoDTO resultado = pedidoService.crear(request, "admin@eleostyle.com");

        assertNotNull(resultado);
        assertEquals(EstadoPedido.EN_PROCESO, resultado.getEstado());
        assertTrue(resultado.getCodigo().startsWith("PED-"));
        assertEquals(1, resultado.getMedidas().size());
        verify(historialEstadoRepository, times(1)).save(any(HistorialEstado.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si fecha estimada de entrega es anterior a fecha de inicio")
    void crearPedido_Error_FechaEstimadaInvalida() {
        CreatePedidoRequest request = new CreatePedidoRequest(
                1L, 1L, 1L,
                LocalDate.now().plusDays(5),
                LocalDate.now(),
                new BigDecimal("100000.00"),
                "Blusa",
                null,
                null
        );

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> pedidoService.crear(request, null));
        assertTrue(ex.getMessage().contains("no puede ser anterior"));
    }

    @Test
    @DisplayName("Debe rechazar creación si la categoría se encuentra inactiva")
    void crearPedido_Error_CategoriaInactiva() {
        categoria.setActivo(false);
        CreatePedidoRequest request = new CreatePedidoRequest(
                1L, 1L, 1L,
                LocalDate.now(),
                LocalDate.now().plusDays(5),
                new BigDecimal("100000.00"),
                "Vestido",
                null,
                null
        );

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> pedidoService.crear(request, null));
        assertTrue(ex.getMessage().contains("inactiva"));
    }

    @Test
    @DisplayName("Debe rechazar creación si tipo de producto no pertenece a la categoría")
    void crearPedido_Error_TipoNoPerteneceACategoria() {
        Categoria otraCategoria = new Categoria();
        otraCategoria.setId(2L);
        otraCategoria.setNombre("Pantalones");
        tipoProducto.setCategoria(otraCategoria);

        CreatePedidoRequest request = new CreatePedidoRequest(
                1L, 1L, 1L,
                LocalDate.now(),
                LocalDate.now().plusDays(5),
                new BigDecimal("100000.00"),
                "Vestido",
                null,
                null
        );

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(tipoProductoRepository.findById(1L)).thenReturn(Optional.of(tipoProducto));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> pedidoService.crear(request, null));
        assertTrue(ex.getMessage().contains("no pertenece a la categoría"));
    }

    @Test
    @DisplayName("Debe cambiar estado a ENTREGADO y registrar fechaEntregaReal actual")
    void cambiarEstado_A_Entregado_AsignaFechaEntregaReal() {
        CambiarEstadoPedidoRequest request = new CambiarEstadoPedidoRequest(
                EstadoPedido.ENTREGADO, "Entrega al cliente en taller"
        );

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));

        PedidoDTO resultado = pedidoService.cambiarEstado(1L, request, "admin@eleostyle.com");

        assertEquals(EstadoPedido.ENTREGADO, resultado.getEstado());
        assertEquals(LocalDate.now(), resultado.getFechaEntregaReal());
        verify(historialEstadoRepository, times(1)).save(any(HistorialEstado.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si se intenta cambiar al mismo estado actual")
    void cambiarEstado_MismoEstado_LanzaExcepcion() {
        CambiarEstadoPedidoRequest request = new CambiarEstadoPedidoRequest(
                EstadoPedido.EN_PROCESO, "Mismo estado"
        );

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        assertThrows(BusinessRuleException.class,
                () -> pedidoService.cambiarEstado(1L, request, null));
    }

    @Test
    @DisplayName("Debe agregar una medida corporal al pedido")
    void agregarMedida_Exitoso() {
        CreateMedidaRequest request = new CreateMedidaRequest("Cintura", new BigDecimal("70.0"), "cm");

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(medidaPedidoRepository.save(any(MedidaPedido.class))).thenAnswer(i -> {
            MedidaPedido m = i.getArgument(0);
            m.setId(10L);
            return m;
        });

        MedidaDTO medidaDTO = pedidoService.agregarMedida(1L, request);

        assertNotNull(medidaDTO);
        assertEquals("Cintura", medidaDTO.getNombreMedida());
        assertEquals(new BigDecimal("70.0"), medidaDTO.getValor());
    }

    @Test
    @DisplayName("Debe rechazar actualización general si el pedido ya fue entregado")
    void actualizarPedido_Error_SiYaEntregado() {
        pedido.setEstado(EstadoPedido.ENTREGADO);
        UpdatePedidoRequest request = new UpdatePedidoRequest(
                1L, 1L, LocalDate.now(), LocalDate.now().plusDays(5),
                new BigDecimal("200000.00"), "Modificado", null
        );

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        assertThrows(BusinessRuleException.class,
                () -> pedidoService.actualizar(1L, request));
    }
}
