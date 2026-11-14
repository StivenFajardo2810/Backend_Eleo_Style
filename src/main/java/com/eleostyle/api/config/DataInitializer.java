package com.eleostyle.api.config;

import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import com.eleostyle.api.modules.cliente.entity.Cliente;
import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import com.eleostyle.api.modules.medida.entity.MedidaPedido;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.HistorialEstado;
import com.eleostyle.api.modules.pedido.entity.Pedido;
import com.eleostyle.api.modules.pedido.repository.HistorialEstadoRepository;
import com.eleostyle.api.modules.pedido.repository.PedidoRepository;
import com.eleostyle.api.modules.usuario.entity.Usuario;
import com.eleostyle.api.modules.usuario.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Inicializador de datos semilla para el entorno de desarrollo y pruebas.
 * Carga usuarios, categorías, clientes y pedidos de prueba si la base de datos está vacía.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final TipoProductoRepository tipoProductoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final HistorialEstadoRepository historialEstadoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           CategoriaRepository categoriaRepository,
                           TipoProductoRepository tipoProductoRepository,
                           ClienteRepository clienteRepository,
                           PedidoRepository pedidoRepository,
                           HistorialEstadoRepository historialEstadoRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.tipoProductoRepository = tipoProductoRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.historialEstadoRepository = historialEstadoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Usuario admin = inicializarUsuarios();
        inicializarCatalogo();
        inicializarClientesYPedidos(admin);
    }

    private Usuario inicializarUsuarios() {
        if (usuarioRepository.count() == 0) {
            log.info("Inicializando usuarios semilla...");
            Usuario admin = new Usuario();
            admin.setNombre("Administrador Eleo Style");
            admin.setEmail("admin@eleostyle.com");
            admin.setPassword(passwordEncoder.encode("Admin123*"));
            admin.setRol("ROLE_ADMIN");
            admin.setActivo(true);
            Usuario guardado = usuarioRepository.save(admin);

            Usuario operario = new Usuario();
            operario.setNombre("Sastre Principal Taller");
            operario.setEmail("operario@eleostyle.com");
            operario.setPassword(passwordEncoder.encode("Operario123*"));
            operario.setRol("ROLE_OPERARIO");
            operario.setActivo(true);
            usuarioRepository.save(operario);

            log.info("Usuarios iniciales creados: admin@eleostyle.com y operario@eleostyle.com");
            return guardado;
        }
        return usuarioRepository.findByEmail("admin@eleostyle.com").orElse(null);
    }

    private void inicializarCatalogo() {
        if (categoriaRepository.count() == 0) {
            log.info("Inicializando categorías y tipos de producto semilla...");

            // 1. Prendas de Vestir
            Categoria prendas = new Categoria();
            prendas.setNombre("Prendas de Vestir");
            prendas.setDescripcion("Confección a medida de ropa casual, formal y de gala.");
            prendas.setActivo(true);
            Categoria prendasGuardada = categoriaRepository.save(prendas);

            List<TipoProducto> tiposPrendas = List.of(
                    new TipoProducto(null, prendasGuardada, "Vestido de Gala", "Vestidos de noche, quinceañeras y eventos especiales.", true),
                    new TipoProducto(null, prendasGuardada, "Traje Formal", "Sacos, blazers y trajes de dos/tres piezas a medida.", true),
                    new TipoProducto(null, prendasGuardada, "Blusa / Camisa", "Camisería personalizada en telas finas.", true),
                    new TipoProducto(null, prendasGuardada, "Pantalón a Medida", "Pantalones de vestir, palazos y cortes rectos.", true),
                    new TipoProducto(null, prendasGuardada, "Falda a Medida", "Faldas tubo, evasé, plisadas y largas.", true)
            );
            tipoProductoRepository.saveAll(tiposPrendas);

            // 2. Disfraces
            Categoria disfraces = new Categoria();
            disfraces.setNombre("Disfraces y Temáticos");
            disfraces.setDescripcion("Disfraces personalizados para teatro, eventos, cosplay y fiestas.");
            disfraces.setActivo(true);
            Categoria disfracesGuardada = categoriaRepository.save(disfraces);

            List<TipoProducto> tiposDisfraces = List.of(
                    new TipoProducto(null, disfracesGuardada, "Disfraz Temático Adulto", "Diseños complejos y caracterizaciones detalladas.", true),
                    new TipoProducto(null, disfracesGuardada, "Disfraz Infantil", "Prendas cómodas y seguras para niños.", true),
                    new TipoProducto(null, disfracesGuardada, "Capa / Accesorio Textil", "Complementos para disfraces y vestuario escénico.", true)
            );
            tipoProductoRepository.saveAll(tiposDisfraces);

            // 3. Uniformes
            Categoria uniformes = new Categoria();
            uniformes.setNombre("Uniformes");
            uniformes.setDescripcion("Dotaciones corporativas, colegiales y conjuntos de trabajo.");
            uniformes.setActivo(true);
            Categoria uniformesGuardada = categoriaRepository.save(uniformes);

            List<TipoProducto> tiposUniformes = List.of(
                    new TipoProducto(null, uniformesGuardada, "Uniforme Corporativo", "Conjuntos empresariales y de oficina.", true),
                    new TipoProducto(null, uniformesGuardada, "Uniforme Escolar", "Uniformes diarios y deportivos de colegio.", true)
            );
            tipoProductoRepository.saveAll(tiposUniformes);

            log.info("Catálogo base inicializado con éxito.");
        }
    }

    private void inicializarClientesYPedidos(Usuario admin) {
        if (clienteRepository.count() == 0) {
            log.info("Inicializando clientes y pedidos de prueba...");

            // Clientes
            Cliente c1 = clienteRepository.save(new Cliente(
                    null, "María Paula Gómez", "3105551234", "mariap@gmail.com",
                    "Calle 127 # 15-30, Bogotá", "Cliente frecuente para trajes de gala"
            ));

            Cliente c2 = clienteRepository.save(new Cliente(
                    null, "Carlos Eduardo Pérez", "3208889900", "carlosp@hotmail.com",
                    "Carrera 43A # 1-50, Medellín", "Solicita trajes formales de 3 piezas"
            ));

            Cliente c3 = clienteRepository.save(new Cliente(
                    null, "Valentina Herrera", "3157774433", "valeriah@gmail.com",
                    "Avenida 6N # 22-10, Cali", "Vestuario para eventos temáticos y obras"
            ));

            Cliente c4 = clienteRepository.save(new Cliente(
                    null, "Colegio San Bernardo", "3001234567", "contacto@sanbernardo.edu.co",
                    "Autopista Norte Km 18, Chía", "Dotación institucional de uniformes escolares"
            ));

            // Obtener categorías y tipos de prenda
            List<Categoria> categorias = categoriaRepository.findAll();
            Categoria catPrendas = categorias.stream().filter(c -> c.getNombre().contains("Prendas")).findFirst().orElse(null);
            Categoria catDisfraces = categorias.stream().filter(c -> c.getNombre().contains("Disfraces")).findFirst().orElse(null);
            Categoria catUniformes = categorias.stream().filter(c -> c.getNombre().contains("Uniformes")).findFirst().orElse(null);

            List<TipoProducto> tipos = tipoProductoRepository.findAll();
            TipoProducto tipoVestido = tipos.stream().filter(t -> t.getNombre().contains("Vestido de Gala")).findFirst().orElse(null);
            TipoProducto tipoTraje = tipos.stream().filter(t -> t.getNombre().contains("Traje Formal")).findFirst().orElse(null);
            TipoProducto tipoDisfraz = tipos.stream().filter(t -> t.getNombre().contains("Disfraz Temático")).findFirst().orElse(null);
            TipoProducto tipoUniforme = tipos.stream().filter(t -> t.getNombre().contains("Uniforme Escolar")).findFirst().orElse(null);

            LocalDate hoy = LocalDate.now();

            // Pedido 1: En Proceso
            if (tipoVestido != null) {
                Pedido p1 = new Pedido(
                        null, "PED-0001", c1, catPrendas, tipoVestido,
                        hoy.minusDays(3), hoy.plusDays(5),
                        new BigDecimal("450000.00"),
                        "Vestido largo de noche en satén azul medianoche con escote corazón.",
                        EstadoPedido.EN_PROCESO,
                        "Requiere prueba intermedia en 3 días"
                );
                p1.addMedida(new MedidaPedido(null, p1, "Busto", new BigDecimal("88.00"), "cm"));
                p1.addMedida(new MedidaPedido(null, p1, "Cintura", new BigDecimal("68.00"), "cm"));
                p1.addMedida(new MedidaPedido(null, p1, "Cadera", new BigDecimal("96.00"), "cm"));
                p1.addMedida(new MedidaPedido(null, p1, "Largo falda", new BigDecimal("110.00"), "cm"));
                Pedido guardadoP1 = pedidoRepository.save(p1);

                historialEstadoRepository.save(new HistorialEstado(
                        null, guardadoP1, null, EstadoPedido.EN_PROCESO,
                        "Toma de medidas inicial y corte de tela", admin
                ));
            }

            // Pedido 2: Listo para entregar
            if (tipoTraje != null) {
                Pedido p2 = new Pedido(
                        null, "PED-0002", c2, catPrendas, tipoTraje,
                        hoy.minusDays(10), hoy.plusDays(1),
                        new BigDecimal("580000.00"),
                        "Traje sastre clásico de dos piezas en paño gris marengo.",
                        EstadoPedido.LISTO_PARA_ENTREGAR,
                        "Prenda planchada y empacada en portatrajes"
                );
                p2.addMedida(new MedidaPedido(null, p2, "Pecho", new BigDecimal("102.00"), "cm"));
                p2.addMedida(new MedidaPedido(null, p2, "Cintura", new BigDecimal("86.00"), "cm"));
                p2.addMedida(new MedidaPedido(null, p2, "Largo manga", new BigDecimal("64.00"), "cm"));
                Pedido guardadoP2 = pedidoRepository.save(p2);

                historialEstadoRepository.save(new HistorialEstado(
                        null, guardadoP2, EstadoPedido.EN_PROCESO, EstadoPedido.LISTO_PARA_ENTREGAR,
                        "Confección finalizada con éxito", admin
                ));
            }

            // Pedido 3: En Proceso
            if (tipoDisfraz != null) {
                Pedido p3 = new Pedido(
                        null, "PED-0003", c3, catDisfraces, tipoDisfraz,
                        hoy.minusDays(1), hoy.plusDays(7),
                        new BigDecimal("320000.00"),
                        "Disfraz temático época victoriana con corsé estructurado y encaje.",
                        EstadoPedido.EN_PROCESO,
                        "Telas importadas provistas por el cliente"
                );
                p3.addMedida(new MedidaPedido(null, p3, "Busto", new BigDecimal("90.00"), "cm"));
                p3.addMedida(new MedidaPedido(null, p3, "Cintura", new BigDecimal("70.00"), "cm"));
                Pedido guardadoP3 = pedidoRepository.save(p3);

                historialEstadoRepository.save(new HistorialEstado(
                        null, guardadoP3, null, EstadoPedido.EN_PROCESO,
                        "Registro de pedido en taller", admin
                ));
            }

            // Pedido 4: Entregado
            if (tipoUniforme != null) {
                Pedido p4 = new Pedido(
                        null, "PED-0004", c4, catUniformes, tipoUniforme,
                        hoy.minusDays(20), hoy.minusDays(5),
                        new BigDecimal("1250000.00"),
                        "Lote de 20 conjuntos escolares con bordado de escudo institucional.",
                        EstadoPedido.ENTREGADO,
                        "Recibido y conforme por la coordinación del colegio"
                );
                p4.setFechaEntregaReal(hoy.minusDays(5));
                Pedido guardadoP4 = pedidoRepository.save(p4);

                historialEstadoRepository.save(new HistorialEstado(
                        null, guardadoP4, EstadoPedido.LISTO_PARA_ENTREGAR, EstadoPedido.ENTREGADO,
                        "Entrega física y liquidación de saldo", admin
                ));
            }

            log.info("Clientes y pedidos semilla creados exitosamente.");
        }
    }
}
