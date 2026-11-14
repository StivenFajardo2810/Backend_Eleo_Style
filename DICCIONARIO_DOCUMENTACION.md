# 📖 Diccionario de Términos y Documentación Técnica — Backend Eleo Style

Este documento es una guía explicativa y conceptual del backend de **Eleo Style**, diseñada para que cualquier desarrollador comprenda el dominio del negocio, la arquitectura de software, las decisiones técnicas y los flujos de datos.

---

## 1. 🧵 Conceptos del Dominio de Negocio (Atelier & Sastrería)

| Término | Definición en el Sistema |
| :--- | :--- |
| **Atelier / Taller** | Entorno físico y operativo donde se confeccionan prendas de vestir exclusivas, trajes sobre medida, disfraces teatrales y dotaciones uniformadas. |
| **Cliente** | Persona o institución que encarga la confección de una o varias prendas. Contiene historial de contacto y pedidos asociados. |
| **Categoría** | Clasificación de alto nivel de las prendas (ej: *Prendas de Vestir*, *Disfraces y Temáticos*, *Uniformes*). |
| **Tipo de Producto** | Modelo o prenda específica perteneciente a una categoría (ej: *Vestido de Gala*, *Traje Formal*, *Blusa/Camisa*, *Pantalón a Medida*, *Disfraz Infantil*). |
| **Pedido (Orden de Confección)** | Contrato de trabajo individual identificado por un código único (ej: `PED-0001`) que vincula a un cliente, una categoría, un tipo de prenda, un precio cotizado, fechas de inicio y entrega, y sus medidas corporales. |
| **Medida de Pedido** | Dimensión física del cliente requerida para el patronaje y confección de una prenda (ej: *Busto*, *Cintura*, *Cadera*, *Largo de Falda*, *Pecho*, *Largo Manga*). Almacena el valor numérico y la unidad (`cm` o `pulgadas`). |
| **Historial de Estado** | Registro de auditoría cronológico e inmutable que almacena quién, cuándo y por qué cambió el estado de producción de un pedido. |

---

## 2. 🔄 Ciclo de Vida de un Pedido (Máquina de Estados)

Los pedidos siguen un flujo de estados estricto y predecible definido en la enumeración `EstadoPedido`:

```mermaid
stateDiagram-v2
    [*] --> EN_PROCESO : Creación del Pedido (toma de medidas y cotización)
    EN_PROCESO --> LISTO_PARA_ENTREGAR : Confección terminada y planchada
    LISTO_PARA_ENTREGAR --> ENTREGADO : Prenda recibida por el cliente y pago liquidado
    ENTREGADO --> [*]
```

- **`EN_PROCESO`**: Estado por defecto al crear el pedido. La prenda se encuentra en corte, patronaje, hilvanado o prueba con el cliente.
- **`LISTO_PARA_ENTREGAR`**: Confección finalizada en el taller. La prenda está terminada, planchada y lista para retiro o despacho.
- **`ENTREGADO`**: El cliente recibió a satisfacción la prenda y se liquidó cualquier saldo pendiente. El sistema asigna automáticamente la `fechaEntregaReal`.

---

## 3. 🏛️ Arquitectura de Software (Capas del Backend)

El proyecto sigue una arquitectura en capas desacopladas dentro de paquetes modulares orientados al dominio (`com.eleostyle.api.modules.*`):

```text
[ Cliente Web / Móvil ] 
          │  HTTP / JSON (REST)
          ▼
┌────────────────────────────────────────┐
│         Capa de Controladores          │  -> @RestController (Mapeo de rutas, validación @Valid)
└───────────────────┬────────────────────┘
                    │ DTOs (Data Transfer Objects)
                    ▼
┌────────────────────────────────────────┐
│           Capa de Servicios            │  -> @Service (Lógica de negocio, reglas de confección, @Transactional)
└───────────────────┬────────────────────┘
                    │ Entidades JPA
                    ▼
┌────────────────────────────────────────┐
│         Capa de Repositorios           │  -> @Repository (Spring Data JPA, Hibernate, Criteria API)
└───────────────────┬────────────────────┘
                    │ SQL / JDBC
                    ▼
┌────────────────────────────────────────┐
│             Base de Datos              │  -> PostgreSQL 16 / H2 (In-Memory)
└────────────────────────────────────────┘
```

### Componentes de Cada Módulo:
1. **`Entity`**: Clases Java mapeadas a tablas relacionales mediante anotaciones JPA (`@Entity`, `@Table`, `@Id`, `@Column`, `@ManyToOne`, `@OneToMany`).
2. **`Repository`**: Interfaces que heredan de `JpaRepository` y `JpaSpecificationExecutor`, proporcionando operaciones CRUD nativas, paginación y consultas dinámicas con Criteria API.
3. **`Service`**: Contiene las reglas de negocio, transaccionalidad (`@Transactional`), cálculos matemáticos y validaciones entre fechas.
4. **`Controller`**: Expone los endpoints REST, documentados con Swagger OpenAPI (`@Operation`, `@Tag`), gestionando los códigos de estado HTTP (200, 201, 204, 400, 404, 500).
5. **`DTO (Data Transfer Object)`**: Objetos planos que modelan el contrato de entrada (`Request`) y de salida (`Response`) hacia el frontend, protegiendo las entidades internas de ciclos de serialización infinita.

---

## 4. 🔐 Glosario de Seguridad y Autenticación

| Componente | Rol en el Sistema |
| :--- | :--- |
| **Spring Security** | Framework central de seguridad en modo **Stateless** (sin sesiones de servidor en memoria). |
| **JWT (JSON Web Token)** | Estándar RFC 7519 para intercambio de credenciales. Cada token contiene en su carga útil (*payload*) el `email`, `id`, `rol` y tiempo de expiración. |
| **`JwtService`** | Servicio que utiliza la biblioteca `JJWT 0.12.6` para firmar criptográficamente tokens con algoritmo HMAC-SHA256 (`Keys.hmacShaKeyFor`) y validar su vigencia. |
| **`JwtAuthenticationFilter`** | Filtro que se ejecuta una vez por petición (`OncePerRequestFilter`), intercepta la cabecera `Authorization: Bearer <token>`, valida la firma y puebla el `SecurityContextHolder`. |
| **`BCryptPasswordEncoder`** | Algoritmo de hash unidireccional y salting utilizado para cifrar de forma segura las contraseñas en la base de datos antes de persistirlas. |
| **`ROLE_ADMIN`** | Rol con privilegios totales: gestión de pedidos, clientes, catálogo y administración de usuarios/accesos. |
| **`ROLE_OPERARIO`** | Rol para personal operativo del taller: visualización y actualización de pedidos, medidas y estados de confección. |

---

## 5. 📦 Glosario de Clases y DTOs Clave

- **`PageResponse<T>`**: Envoltorio genérico de paginación que traduce la estructura interna de Spring Data al formato con propiedades en español (`content`, `pagina`, `tamano`, `totalElementos`, `totalPaginas`, `esUltima`) consumido por el frontend en React.
- **`DashboardDTO`**: Objeto analítico que expone métricas ejecutivas: conteo de pedidos en proceso, listos, entregados, facturación estimada del mes, alertas de pedidos próximos a vencer o atrasados, y desglose porcentual por categoría de prendas.
- **`DataInitializer`**: Componente de arranque (`CommandLineRunner`) que inspecciona la base de datos y, si se encuentra vacía, auto-genera los usuarios base (`admin` y `operario`), las 3 categorías matrices con 10 modelos de confección, clientes frecuentes y pedidos iniciales con medidas corporales reales.
- **`CorsConfig`**: Configuración de Intercambio de Recursos de Origen Cruzado que habilita la comunicación sin bloqueos del navegador desde orígenes locales (`localhost:4200`, `localhost:3000`, `localhost:5173`).

---

## 6. 🌐 Ambientes y Perfiles de Base de Datos

- **Perfil `dev` (`application-dev.yml`):**
  - Diseñado para desarrollo conectado a PostgreSQL en contenedor Docker (`localhost:5432`).
  - Hibernate configurado con `ddl-auto: update` para conservar los datos persistidos en el volumen Docker.
- **Perfil `local` (`application-local.yml`):**
  - Diseñado para ejecución rápida e inmediata sin necesidad de levantar contenedores.
  - Utiliza base de datos en memoria **H2** (`jdbc:h2:mem:eleo_style_db`) con consola web habilitada en `/h2-console`.
- **Perfil `prod` (`application-prod.yml`):**
  - Diseñado para despliegue en la nube (AWS, Render, Railway, etc.), alimentado 100% por variables de entorno del sistema.
