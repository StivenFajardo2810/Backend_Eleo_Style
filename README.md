# Backend — Sistema de Gestión de Pedidos

API REST para gestionar clientes, pedidos, medidas, categorías, tipos de producto, estados y usuarios.

## Funcionalidades
- CRUD de clientes.
- CRUD de pedidos.
- Registro de medidas por pedido.
- Categorías y tipos de producto.
- Estados: `EN_PROCESO`, `LISTO_PARA_ENTREGAR`, `ENTREGADO`.
- Filtros por estado, fechas, cliente y categoría.
- Dashboard de indicadores.
- Autenticación y autorización del rol administrador ya que es el unico rol dentro de la aplicacion.
- Validación de datos y manejo centralizado de errores.

## Arquitectura sugerida
```text
backend/
├── src/
│   ├── controllers/
│   ├── services/
│   ├── repositories/
│   ├── models/
│   ├── dto/
│   ├── security/
│   └── config/
├── tests/
├── .env.example
└── README.md
```

## Entidades
- Cliente
- Pedido
- Medida
- Categoría
- TipoProducto
- Usuario
- HistorialEstado

## API principal
```text
POST   /api/auth/login
GET    /api/clientes
POST   /api/clientes
GET    /api/clientes/{id}
PUT    /api/clientes/{id}
DELETE /api/clientes/{id}

GET    /api/pedidos
POST   /api/pedidos
GET    /api/pedidos/{id}
PUT    /api/pedidos/{id}
PATCH  /api/pedidos/{id}/estado
DELETE /api/pedidos/{id}

GET    /api/categorias
GET    /api/tipos-producto
GET    /api/dashboard
```

## Ejecución
Los comandos exactos dependen del framework elegido. La aplicación debe exponer la API en un puerto configurable y conectarse a la base de datos indicada mediante variables de entorno.

## Reglas importantes
- La fecha de entrega no puede ser anterior a la fecha de inicio.
- El precio debe ser >= 0.
- El pedido requiere cliente, categoría y tipo de producto.
- Un pedido nuevo inicia en `EN_PROCESO`.
- Validar siempre en backend, aunque el frontend también valide.

## Pruebas
Incluir pruebas unitarias, integración de endpoints, validaciones y flujo completo del pedido.

## Documentación
Se recomienda documentar la API con OpenAPI/Swagger.

## Fases del proyecto

1. **Fase 1 – Inicialización y configuración base**  
   Creación del proyecto Spring Boot, configuración de Maven Wrapper, perfiles, CORS, OpenApi/Swagger y pruebas iniciales.

2. **Fase 2 – Modelo de datos y repositorios**  
   Definición de entidades JPA (Cliente, Pedido, Medida, Categoría, TipoProducto, Usuario, HistorialEstado) y sus repositorios con consultas derivadas y personalizadas.

3. **Fase 3 – Seguridad y gestión de usuarios**  
   Implementación de autenticación JWT, roles (`ADMIN`, `OPERARIO`), filtros de seguridad, controlador de login y servicio CRUD de usuarios con bcrypt.

4. **Fase 4 – Catálogos y Clientes (CRUD, búsqueda, paginación)** ✅  
   - `ClienteService` completo con operaciones CRUD y búsqueda paginada (`buscarPaginado`).  
   - `CatalogoService` completo con borrado lógico (`soft-delete`) y desactivación en cascada para Categorías y Tipos de Producto.  
   - Controladores REST implementados y securizados con JWT + `@PreAuthorize("hasRole('ADMIN')")`: `ClienteController`, `CategoriaController`, `TipoProductoController`.  
   - DTOs (`Request`/`Response`) con validaciones Jakarta Bean Validation (`@Valid`).  
   - Documentación OpenAPI / Swagger 3 (`@Tag`, `@Operation`, `@SecurityRequirement`).  
   - Batería de 36 pruebas automatizadas (unitarias con Mockito e integración HTTP con MockMvc) pasando al 100%.

5. **Fase 5 – Núcleo del Negocio: Pedidos, Medidas y Trazabilidad** ✅  
   - `PedidoService` transaccional con generación de códigos deterministas (`PED-YYYY-XXXX`).  
   - Máquina de estados (`EN_PROCESO` $\rightarrow$ `LISTO_PARA_ENTREGAR` $\rightarrow$ `ENTREGADO`) con asignación automática de `fechaEntregaReal`.  
   - Auditoría inmutable de cambios de estado (`HistorialEstado`) asociando el usuario autenticado.  
   - Gestión flexible de medidas corporales (`MedidaPedido`) al crear pedidos o añadirlas dinámicamente.  
   - Búsqueda avanzada multicriterio paginada (`PageResponse<PedidoResumenDTO>`).  
   - `PedidoController` securizado con JWT (`@PreAuthorize("hasRole('ADMIN')")`) y documentado en Swagger.  
   - Batería de 51 pruebas automatizadas pasando exitosamente (unitarias e integración).

6. **Fase 6 – Dashboard y Métricas de Negocio** ✅  
   - `DashboardService` con consultas agregadas para KPIs ejecutivos consolidados:
     * Total de pedidos activos (`EN_PROCESO`) y listos para entrega (`LISTO_PARA_ENTREGAR`).
     * Total de pedidos e ingresos acumulados del mes en curso.
     * Total de clientes registrados.
     * Alertas de pedidos próximos a vencer (próximos 7 días) y pedidos atrasados.
     * Distribución porcentual y conteo agrupado por categorías de prenda.
   - `DashboardController` con endpoint `GET /api/dashboard` securizado con `ROLE_ADMIN` y documentado en OpenAPI 3.
   - Batería de 53 pruebas automatizadas pasando al 100%.

7. **Fase 7 – Preparación para Producción, Docker y CI/CD** ✅  
   - Containerización con `Dockerfile` multi-stage (Java 25 / Eclipse Temurin).
   - Orquestación con `docker-compose.yml` (PostgreSQL 16 + Spring Boot API con healthcheck).
   - Inicialización automática de datos semilla configurable (`DataInitializer`).
   - Pipeline de integración continua con GitHub Actions (`.github/workflows/ci.yml`).

8. **Fase 8 – Integración con Frontend y Clientes**  
   Consumo de la API desde interfaces web/móviles y SDKs cliente generados.

## 🐳 Despliegue con Docker

```bash
# Construir la imagen y levantar PostgreSQL 16 + Backend
docker compose up --build -d

# Consultar los logs en tiempo real
docker compose logs -f backend

# Detener los contenedores
docker compose down
```

La API estará disponible en `http://localhost:8080` y la documentación interactiva en `http://localhost:8080/swagger-ui.html`.
