# 🗺️ Índice y Mapa Arquitectónico — Backend Eleo Style

> **Proyecto:** Backend Eleo Style (API REST de Gestión de Taller y Pedidos de Confección)  
> **Framework:** Spring Boot 4.0.8 (Java 25)  
> **Persistencia:** Spring Data JPA + Hibernate  
> **Seguridad:** Spring Security + JJWT 0.12.6 + BCrypt  
> **Documentación:** Springdoc OpenAPI (Swagger 3)  

---

## 1. 📁 Estructura General del Proyecto

```text
Backend_Eleo_Style/
├── .env / .env.example            # Variables de entorno (DB, JWT, CORS, PORT)
├── docker-compose.yml             # Contenedor PostgreSQL 16 (eleo_style_db:5432)
├── pom.xml                        # Dependencias Maven y configuración del build
├── mvnw / mvnw.cmd                # Maven Wrapper
├── PROJECT_INDEX.md               # Este índice técnico
├── DICCIONARIO_DOCUMENTACION.md   # Glosario y diccionario de arquitectura
├── README.md                      # Documentación completa de ejecución y despliegue
└── src/
    ├── main/
    │   ├── java/com/eleostyle/api/
    │   │   ├── BackendEleoStyleApplication.java   # Clase principal @SpringBootApplication
    │   │   ├── common/
    │   │   │   ├── controller/
    │   │   │   │   └── HealthController.java      # GET /api/health
    │   │   │   └── dto/
    │   │   │       └── PageResponse.java          # Wrapper paginado genérico (español e inglés)
    │   │   ├── config/
    │   │   │   ├── CorsConfig.java                # Reglas CORS (4200, 3000, 5173)
    │   │   │   ├── DataInitializer.java           # Seed runner (Admin + Operario + Catálogo + Clientes + Pedidos)
    │   │   │   └── OpenApiConfig.java             # OpenAPI Swagger UI con Bearer JWT
    │   │   ├── modules/
    │   │   │   ├── catalogo/                      # Módulo de Categorías y Tipos de Prenda
    │   │   │   │   ├── controller/                # CategoriaController, TipoProductoController
    │   │   │   │   ├── dto/                       # CategoriaDTO, TipoProductoDTO
    │   │   │   │   ├── entity/                    # Categoria, TipoProducto
    │   │   │   │   ├── repository/                # CategoriaRepository, TipoProductoRepository
    │   │   │   │   └── service/                   # CatalogoService
    │   │   │   ├── cliente/                       # Módulo de Clientes
    │   │   │   │   ├── controller/                # ClienteController
    │   │   │   │   ├── dto/                       # ClienteDTO, ClienteRequest
    │   │   │   │   ├── entity/                    # Cliente
    │   │   │   │   ├── repository/                # ClienteRepository
    │   │   │   │   └── service/                   # ClienteService
    │   │   │   ├── dashboard/                     # Módulo de Analítica y Métricas
    │   │   │   │   ├── controller/                # DashboardController
    │   │   │   │   ├── dto/                       # DashboardDTO
    │   │   │   │   └── service/                   # DashboardService
    │   │   │   ├── medida/                        # Módulo de Medidas corporales
    │   │   │   │   ├── entity/                    # MedidaPedido
    │   │   │   │   └── repository/                # MedidaPedidoRepository
    │   │   │   ├── pedido/                        # Módulo de Pedidos y Trazabilidad
    │   │   │   │   ├── controller/                # PedidoController
    │   │   │   │   ├── dto/                       # PedidoDTO, PedidoRequest, CambiarEstadoRequest, MedidaRequest
    │   │   │   │   ├── entity/                    # Pedido, HistorialEstado, EstadoPedido (Enum)
    │   │   │   │   ├── repository/                # PedidoRepository (JpaSpecificationExecutor)
    │   │   │   │   └── service/                   # PedidoService
    │   │   │   └── usuario/                       # Módulo de Usuarios y Autenticación
    │   │   │       ├── controller/                # AuthController, UsuarioController
    │   │   │       ├── dto/                       # LoginRequest, AuthResponse, UsuarioDTO, UsuarioCreateDTO, UsuarioUpdateDTO, PasswordUpdateDTO
    │   │   │       ├── entity/                    # Usuario
    │   │   │       ├── repository/                # UsuarioRepository
    │   │   │       └── service/                   # AuthService, UsuarioService
    │   │   └── security/
    │   │       ├── JwtService.java                # Token provider JJWT 0.12.6
    │   │       ├── JwtAuthenticationFilter.java   # Filtro de autenticación Bearer
    │   │       └── SecurityConfig.java            # Spring Security FilterChain + PasswordEncoder
    │   └── resources/
    │       ├── application.yml                    # Configuración base (JWT, Swagger, CORS)
    │       ├── application-dev.yml                # Perfil dev: PostgreSQL (localhost:5432)
    │       ├── application-local.yml              # Perfil local: H2 en memoria (/h2-console)
    │       └── application-prod.yml               # Perfil prod: PostgreSQL productivo
    └── test/                                      # Pruebas unitarias e integración de repositorios
```

---

## 2. 🗄️ Modelo de Datos (Entidades JPA)

```mermaid
erDiagram
    USUARIOS ||--o{ HISTORIAL_ESTADOS : "cambiadoPor"
    CLIENTES ||--o{ PEDIDOS : "tiene"
    CATEGORIAS ||--o{ TIPOS_PRODUCTO : "contiene"
    CATEGORIAS ||--o{ PEDIDOS : "categoriza"
    TIPOS_PRODUCTO ||--o{ PEDIDOS : "define"
    PEDIDOS ||--o{ MEDIDAS_PEDIDO : "incluye"
    PEDIDOS ||--o{ HISTORIAL_ESTADOS : "registra"

    USUARIOS {
        Long id PK
        String nombre
        String email UK
        String password
        String rol "ROLE_ADMIN / ROLE_OPERARIO"
        Boolean activo
        LocalDateTime fechaCreacion
        LocalDateTime fechaActualizacion
    }

    CLIENTES {
        Long id PK
        String nombre
        String telefono
        String email
        String direccion
        String observaciones
        LocalDateTime fechaCreacion
        LocalDateTime fechaActualizacion
    }

    CATEGORIAS {
        Long id PK
        String nombre UK
        String descripcion
        Boolean activo
    }

    TIPOS_PRODUCTO {
        Long id PK
        Long categoria_id FK
        String nombre
        String descripcion
        Boolean activo
    }

    PEDIDOS {
        Long id PK
        String codigo UK
        Long cliente_id FK
        Long categoria_id FK
        Long tipo_producto_id FK
        LocalDate fechaInicio
        LocalDate fechaEstimadaEntrega
        LocalDate fechaEntregaReal
        BigDecimal precio
        String descripcion
        EstadoPedido estado "EN_PROCESO | LISTO_PARA_ENTREGAR | ENTREGADO"
        String notas
        LocalDateTime fechaCreacion
        LocalDateTime fechaActualizacion
    }

    MEDIDAS_PEDIDO {
        Long id PK
        Long pedido_id FK
        String nombreMedida "Busto, Cintura, Largo..."
        BigDecimal valor
        String unidad "cm"
    }

    HISTORIAL_ESTADOS {
        Long id PK
        Long pedido_id FK
        EstadoPedido estadoAnterior
        EstadoPedido estadoNuevo
        String motivoONota
        Long cambiadoPorUsuario FK
        LocalDateTime fechaCambio
    }
```

---

## 3. 🔍 Repositorios Spring Data JPA

| Repositorio | Archivo | Consultas Principales |
| :--- | :--- | :--- |
| **`UsuarioRepository`** | [`UsuarioRepository.java`](file:///c:/Users/stive/OneDrive/Documentos/GitHub/Backend_Eleo_Style/src/main/java/com/eleostyle/api/modules/usuario/repository/UsuarioRepository.java) | `findByEmail`, `existsByEmail`, `findByActivoTrue` |
| **`ClienteRepository`** | [`ClienteRepository.java`](file:///c:/Users/stive/OneDrive/Documentos/GitHub/Backend_Eleo_Style/src/main/java/com/eleostyle/api/modules/cliente/repository/ClienteRepository.java) | `findByNombreContainingIgnoreCase`, `findByEmail`, `findByTelefono` |
| **`CategoriaRepository`** | [`CategoriaRepository.java`](file:///c:/Users/stive/OneDrive/Documentos/GitHub/Backend_Eleo_Style/src/main/java/com/eleostyle/api/modules/catalogo/repository/CategoriaRepository.java) | `findByActivoTrue`, `findByNombreIgnoreCase` |
| **`TipoProductoRepository`** | [`TipoProductoRepository.java`](file:///c:/Users/stive/OneDrive/Documentos/GitHub/Backend_Eleo_Style/src/main/java/com/eleostyle/api/modules/catalogo/repository/TipoProductoRepository.java) | `findByCategoriaIdAndActivoTrue`, `findByActivoTrue` |
| **`PedidoRepository`** | [`PedidoRepository.java`](file:///c:/Users/stive/OneDrive/Documentos/GitHub/Backend_Eleo_Style/src/main/java/com/eleostyle/api/modules/pedido/repository/PedidoRepository.java) | `findByCodigo`, `findAll(Specification, Pageable)`, `countByEstado`, `findByFechaEstimadaEntregaBetweenAndEstadoNot` |
| **`MedidaPedidoRepository`** | [`MedidaPedidoRepository.java`](file:///c:/Users/stive/OneDrive/Documentos/GitHub/Backend_Eleo_Style/src/main/java/com/eleostyle/api/modules/medida/repository/MedidaPedidoRepository.java) | `findByPedidoId` |
| **`HistorialEstadoRepository`** | [`HistorialEstadoRepository.java`](file:///c:/Users/stive/OneDrive/Documentos/GitHub/Backend_Eleo_Style/src/main/java/com/eleostyle/api/modules/pedido/repository/HistorialEstadoRepository.java) | `findByPedidoIdOrderByFechaCambioDesc` |

---

## 4. 🚦 Matriz de Endpoints de la API

| Endpoint | Método | Módulo | Descripción |
| :--- | :--- | :--- | :--- |
| `/api/health` | `GET` | Common | Verificación de estado del servicio (`UP`) |
| `/api/auth/login` | `POST` | Usuario | Inicio de sesión con email/password y retorno de JWT |
| `/api/dashboard` | `GET` | Dashboard | Métricas de pedidos, alertas de entrega e ingresos |
| `/api/categorias` | `GET` | Catálogo | Listado de categorías activas con tipos de producto |
| `/api/tipos-producto` | `GET` | Catálogo | Listado de tipos de producto (filtro por categoría) |
| `/api/clientes` | `GET`, `POST` | Clientes | Listar todos y registrar nuevo cliente |
| `/api/clientes/{id}` | `GET`, `PUT`, `DELETE`| Clientes | Consulta de detalle, actualización y eliminación |
| `/api/pedidos` | `GET`, `POST` | Pedidos | Listado paginado con filtros (`query`, `estado`, `categoriaId`, `desde`, `hasta`) y creación |
| `/api/pedidos/{id}` | `GET`, `PUT`, `DELETE`| Pedidos | Detalle, edición y borrado de pedido |
| `/api/pedidos/codigo/{codigo}` | `GET` | Pedidos | Consulta por código único (ej: `PED-0001`) |
| `/api/pedidos/{id}/estado` | `PATCH` | Pedidos | Transición de estado con auditoría inmutable |
| `/api/pedidos/{id}/medidas` | `POST` | Pedidos | Actualización de medidas corporales |
| `/api/usuarios` | `GET`, `POST` | Usuario | Listado y alta de cuentas |
| `/api/usuarios/{id}` | `GET`, `PUT`, `DELETE`| Usuario | Consulta, edición y baja de cuenta |
| `/api/usuarios/{id}/password` | `PATCH` | Usuario | Actualización segura de contraseña |
| `/api/usuarios/{id}/estado` | `PATCH` | Usuario | Activación / Desactivación de cuenta |
