package com.eleostyle.api.repository;

import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import com.eleostyle.api.modules.cliente.entity.Cliente;
import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import com.eleostyle.api.modules.medida.entity.MedidaPedido;
import com.eleostyle.api.modules.medida.repository.MedidaPedidoRepository;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.HistorialEstado;
import com.eleostyle.api.modules.pedido.entity.Pedido;
import com.eleostyle.api.modules.pedido.repository.HistorialEstadoRepository;
import com.eleostyle.api.modules.pedido.repository.PedidoRepository;
import com.eleostyle.api.modules.usuario.entity.RolUsuario;
import com.eleostyle.api.modules.usuario.entity.Usuario;
import com.eleostyle.api.modules.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class RepositoryIntegrationTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private TipoProductoRepository tipoProductoRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private MedidaPedidoRepository medidaPedidoRepository;

    @Autowired
    private HistorialEstadoRepository historialEstadoRepository;

    private Usuario operario;
    private Cliente cliente;
    private Categoria categoria;
    private TipoProducto tipoProducto;

    @BeforeEach
    void setUp() {
        // 1. Guardar Usuario
        operario = new Usuario(null, "Operario Costura", "operario@eleostyle.com", "secretHash", RolUsuario.ROLE_ADMIN, true);
        operario = usuarioRepository.save(operario);

        // 2. Guardar Cliente
        cliente = new Cliente(null, "Carolina Morales", "3001234567", "carolina@example.com", "Calle 123 #45-67", "Cliente frecuente");
        cliente = clienteRepository.save(cliente);

        // 3. Guardar Categoría y Tipo
        categoria = new Categoria(null, "Vestidos de Gala", "Vestidos para ocasiones especiales", true);
        categoria = categoriaRepository.save(categoria);

        tipoProducto = new TipoProducto(null, categoria, "Vestido Quinceañera", "Corte princesa con pedrería", true);
        tipoProducto = tipoProductoRepository.save(tipoProducto);
    }

    @Test
    @DisplayName("Debe persistir un Pedido con Medidas e Historial en cascada correctamente")
    void debePersistirPedidoConRelacionesEnCascada() {
        // Arrange
        Pedido pedido = new Pedido(
                null,
                "PED-2026-0001",
                cliente,
                categoria,
                tipoProducto,
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 20),
                new BigDecimal("450000.00"),
                "Vestido en satén azul rey con escote en V y bordado artesanal.",
                EstadoPedido.EN_PROCESO,
                "Incluye prueba de ajuste el 15 de septiembre."
        );

        MedidaPedido m1 = new MedidaPedido(null, pedido, "Busto", new BigDecimal("92.50"), "cm");
        MedidaPedido m2 = new MedidaPedido(null, pedido, "Cintura", new BigDecimal("70.00"), "cm");
        MedidaPedido m3 = new MedidaPedido(null, pedido, "Cadera", new BigDecimal("98.00"), "cm");
        MedidaPedido m4 = new MedidaPedido(null, pedido, "Largo Total", new BigDecimal("145.00"), "cm");

        pedido.addMedida(m1);
        pedido.addMedida(m2);
        pedido.addMedida(m3);
        pedido.addMedida(m4);

        HistorialEstado h1 = new HistorialEstado(
                null,
                pedido,
                null,
                EstadoPedido.EN_PROCESO,
                "Registro inicial del pedido por solicitud del cliente.",
                operario
        );
        pedido.addHistorialEstado(h1);

        // Act
        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        // Assert
        assertThat(pedidoGuardado.getId()).isNotNull();
        assertThat(pedidoGuardado.getCodigo()).isEqualTo("PED-2026-0001");
        assertThat(pedidoGuardado.getMedidas()).hasSize(4);
        assertThat(pedidoGuardado.getHistorialEstados()).hasSize(1);

        // Validar búsqueda directa por código
        Optional<Pedido> encontrado = pedidoRepository.findByCodigo("PED-2026-0001");
        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getCliente().getNombre()).isEqualTo("Carolina Morales");
        assertThat(encontrado.get().getTipoProducto().getNombre()).isEqualTo("Vestido Quinceañera");

        // Validar repositorio de medidas
        List<MedidaPedido> medidas = medidaPedidoRepository.findByPedidoId(pedidoGuardado.getId());
        assertThat(medidas).hasSize(4);

        // Validar repositorio de historial
        List<HistorialEstado> historial = historialEstadoRepository.findByPedidoIdOrderByFechaCambioDesc(pedidoGuardado.getId());
        assertThat(historial).hasSize(1);
        assertThat(historial.get(0).getEstadoNuevo()).isEqualTo(EstadoPedido.EN_PROCESO);
        assertThat(historial.get(0).getCambiadoPorUsuario().getEmail()).isEqualTo("operario@eleostyle.com");
    }

    @Test
    @DisplayName("Debe consultar pedidos por estado y fechas estimadas correctamente")
    void debeFiltrarPedidosPorEstadoYFechas() {
        // Arrange
        Pedido p1 = new Pedido(
                null, "PED-2026-0002", cliente, categoria, tipoProducto,
                LocalDate.now().minusDays(10), LocalDate.now().minusDays(2),
                new BigDecimal("250000.00"), "Vestido corto atrasado", EstadoPedido.EN_PROCESO, null
        );
        Pedido p2 = new Pedido(
                null, "PED-2026-0003", cliente, categoria, tipoProducto,
                LocalDate.now().minusDays(5), LocalDate.now().plusDays(2),
                new BigDecimal("180000.00"), "Falda próxima a vencer", EstadoPedido.LISTO_PARA_ENTREGAR, null
        );
        pedidoRepository.saveAll(List.of(p1, p2));

        // Act
        List<Pedido> enProceso = pedidoRepository.findByEstado(EstadoPedido.EN_PROCESO);
        List<Pedido> listos = pedidoRepository.findByEstado(EstadoPedido.LISTO_PARA_ENTREGAR);
        List<Pedido> atrasados = pedidoRepository.findByFechaEstimadaEntregaBeforeAndEstadoNot(LocalDate.now(), EstadoPedido.ENTREGADO);
        List<Pedido> proximos = pedidoRepository.findByFechaEstimadaEntregaBetweenAndEstadoNot(LocalDate.now(), LocalDate.now().plusDays(3), EstadoPedido.ENTREGADO);

        // Assert
        assertThat(enProceso).hasSize(1);
        assertThat(listos).hasSize(1);
        assertThat(atrasados).hasSize(1);
        assertThat(atrasados.get(0).getCodigo()).isEqualTo("PED-2026-0002");
        assertThat(proximos).hasSize(1);
        assertThat(proximos.get(0).getCodigo()).isEqualTo("PED-2026-0003");
    }

    @Test
    @DisplayName("Debe buscar clientes con filtro parcial por nombre o teléfono")
    void debeBuscarClientesPorFiltro() {
        // Arrange
        Cliente c2 = new Cliente(null, "Carlos Rodríguez", "3159988776", "carlos@example.com", "Carrera 7", null);
        clienteRepository.save(c2);

        // Act
        Page<Cliente> resultado = clienteRepository.buscarPorFiltro("car", PageRequest.of(0, 10));

        // Assert
        assertThat(resultado.getTotalElements()).isEqualTo(2); // Carolina y Carlos
    }

    @Test
    @DisplayName("Debe verificar unicidad y existencia en repositorios de usuarios y categorías")
    void debeVerificarExistencias() {
        assertThat(usuarioRepository.existsByEmail("operario@eleostyle.com")).isTrue();
        assertThat(usuarioRepository.existsByEmail("noexiste@eleostyle.com")).isFalse();

        assertThat(categoriaRepository.existsByNombreIgnoreCase("vestidos de gala")).isTrue();
        assertThat(categoriaRepository.existsByNombreIgnoreCase("calzado")).isFalse();
    }
}
