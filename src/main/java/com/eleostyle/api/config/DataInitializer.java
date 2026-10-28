package com.eleostyle.api.config;

import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import com.eleostyle.api.modules.usuario.entity.RolUsuario;
import com.eleostyle.api.modules.usuario.entity.Usuario;
import com.eleostyle.api.modules.usuario.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Inicializador de datos semilla para el entorno de desarrollo y pruebas.
 * Carga categorías, tipos de prendas y un usuario administrador inicial si la base está vacía.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final TipoProductoRepository tipoProductoRepository;
    private final PasswordEncoder passwordEncoder;

    @org.springframework.beans.factory.annotation.Value("${app.default-admin.nombre:Administrador Eleo Style}")
    private String defaultAdminNombre;

    @org.springframework.beans.factory.annotation.Value("${app.default-admin.email:admin@eleostyle.com}")
    private String defaultAdminEmail;

    @org.springframework.beans.factory.annotation.Value("${app.default-admin.password:Admin123*}")
    private String defaultAdminPassword;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           CategoriaRepository categoriaRepository,
                           TipoProductoRepository tipoProductoRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.tipoProductoRepository = tipoProductoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        inicializarUsuarios();
        inicializarCatalogo();
    }

    private void inicializarUsuarios() {
        if (usuarioRepository.count() == 0) {
            log.info("Inicializando usuario administrador semilla...");
            Usuario admin = new Usuario();
            admin.setNombre(defaultAdminNombre);
            admin.setEmail(defaultAdminEmail);
            admin.setPassword(passwordEncoder.encode(defaultAdminPassword));
            admin.setRol(RolUsuario.ROLE_ADMIN);
            admin.setActivo(true);
            usuarioRepository.save(admin);
            log.info("Usuario administrador inicializado exitosamente: {}", defaultAdminEmail);
        }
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
}
