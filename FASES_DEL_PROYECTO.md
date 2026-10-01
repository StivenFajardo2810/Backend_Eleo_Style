# Documento Maestro: Fases del Proyecto Backend — Eleo Style

> **Alcance del Proyecto**: Desarrollo exclusivo del backend (API RESTful en Spring Boot / Java 25 / PostgreSQL / JPA / JWT / OpenAPI) preparado para ser consumido de manera inmediata y limpia por cualquier frontend o cliente externo.

---

## 🧭 Visión General de las Fases

```mermaid
flowchart TD
    F1[Fase 1: Configuración Base] --> F2[Fase 2: Modelo de Datos & Repositorios]
    F2 --> F3[Fase 3: Seguridad JWT & Usuarios]
    F3 --> F4[Fase 4: Catálogos & Clientes]
    F4 --> F5[Fase 5: Núcleo del Negocio - Pedidos & Medidas]
    F5 --> F6[Fase 6: Dashboard & Métricas de Negocio]
    F6 --> F7[Fase 7: Robustez, Documentación OpenAPI & Despliegue Docker]
    
    style F1 fill:#d4edda,stroke:#28a745
    style F2 fill:#d4edda,stroke:#28a745
    style F3 fill:#d4edda,stroke:#28a745
    style F4 fill:#d4edda,stroke:#28a745
    style F5 fill:#fff3cd,stroke:#ffc107
    style F6 fill:#e2e3e5,stroke:#6c757d
    style F7 fill:#e2e3e5,stroke:#6c757d
```

| Fase | Título | Estado | Objetivo Principal |
|---|---|---|---|
| **Fase 1** | Configuración base y dependencias | ✅ **Completada** | Maven, profiles (dev, prod, test), CORS, OpenAPI, Jackson y dependencias de test corregidas. |
| **Fase 2** | Modelo de datos y persistencia | ✅ **Completada** | Entidades JPA y repositorios con índices y queries derivadas. |
| **Fase 3** | Seguridad y gestión de usuarios | ✅ **Completada** | Autenticación JWT stateless, `RolUsuario.ROLE_ADMIN`, CRUD y cambio de credenciales. |
| **Fase 4** | Catálogos y Clientes | ✅ **Completada** | CRUD de clientes con búsqueda paginada; categorías y tipos de prendas con borrado lógico (`activo=false`). 36/36 tests OK. |
| **Fase 5** | Núcleo del Negocio: Pedidos, Medidas e Historial | ✅ **Completada** | Máquina de estados, generación de código, transiciones, registro de medidas y auditoría de cambios. |
| **Fase 6** | Dashboard y Métricas de Negocio | ✅ **Completada** | Indicadores ejecutivos, KPIs de ingresos, conteo por estado, pedidos atrasados o próximos a entregar. |
| **Fase 7** | Preparación para Producción, Docker y CI/CD | ✅ **Completada** | Empaquetado en contenedor Docker multi-stage, `docker-compose.yml` con PostgreSQL 16, variables de entorno, DataSeeder configurable y GitHub Actions CI. |
| **Fase 8** | Integración con Frontend y Clientes | 📋 **Planificada** | Consumo de la API desde interfaces web/móviles y SDKs cliente generados. |

---

## 📋 Detalle Paso a Paso de las Fases

---

### ✅ FASE 1: Configuración Base y Dependencias (Completada)
- **Paso 1.1**: Configuración de perfiles (`application-dev.yml`, `application-prod.yml`, `application-test.yml`).
- **Paso 1.2**: Ajuste de CORS para orígenes permitidos de desarrollo local.
- **Paso 1.3**: Corrección de artefactos de test en `pom.xml` hacia las dependencias oficiales `spring-boot-starter-test` y `spring-security-test`.
- **Paso 1.4**: Configuración de `OpenApiConfig` para documentación Swagger con soporte Bearer JWT.

---

### ✅ FASE 2: Modelo de Datos y Repositorios (Completada)
- **Paso 2.1**: Mapeo relacional de entidades JPA: `Cliente`, `Categoria`, `TipoProducto`, `Pedido`, `MedidaPedido`, `HistorialEstado` y `Usuario`.
- **Paso 2.2**: Definición del enum `RolUsuario` (`ROLE_ADMIN`) y del enum `EstadoPedido` (`EN_PROCESO`, `LISTO_PARA_ENTREGAR`, `ENTREGADO`).
- **Paso 2.3**: Creación de repositorios Spring Data JPA con índices de búsqueda (`PedidoRepository`, `ClienteRepository`, `CategoriaRepository`, `TipoProductoRepository`, `MedidaPedidoRepository`, `HistorialEstadoRepository`).

---

### ✅ FASE 3: Seguridad JWT y Gestión de Usuarios (Completada)
- **Paso 3.1**: Implementación de `JwtTokenProvider` (generación, validación, extracción de claims) y filtro `JwtAuthenticationFilter`.
- **Paso 3.2**: Configuración de `SecurityConfig` para políticas sin estado (Stateless), excepciones 401 personalizadas y autorización `@PreAuthorize`.
- **Paso 3.3**: Endpoints de autenticación: `POST /api/auth/login` y `GET /api/auth/me`.
- **Paso 3.4**: Endpoints de administración: `UsuarioController` con listado, consulta, creación, actualización, cambio de contraseña, alternado de estado y borrado (`DELETE /api/usuarios/{id}`).

---

### ✅ FASE 4: Catálogos y Clientes (Completada)
- **Paso 4.1**: `ClienteService` y `ClienteController` con listado, detalle, alta, modificación, eliminación y búsqueda paginada con filtro libre (`/api/clientes/buscar`).
- **Paso 4.2**: `CatalogoService` con borrado lógico (`activo = false`) tanto para categorías como tipos de producto. Al desactivar una categoría, se desactivan sus tipos vinculados.
- **Paso 4.3**: `CategoriaController` y `TipoProductoController` con soporte de filtrado (`?categoriaId=&soloActivos=`).
- **Paso 4.4**: Batería de pruebas automatizadas (36 tests pasando exitosamente).

---

### ⏳ FASE 5: Núcleo del Negocio — Pedidos, Medidas y Trazabilidad (Siguiente)

El objetivo es implementar el core del taller de confección: gestión integral del pedido, toma de medidas corporales flexibles y registro inmutable del ciclo de vida del pedido.

#### Paso 5.1: DTOs del Módulo de Pedidos y Medidas
- `CreateMedidaRequest`: `nombreMedida` (ej: "Busto", "Cintura", "Largo falda"), `valor`, `unidad` (por defecto "cm").
- `MedidaDTO`: representación pública de cada medida.
- `CreatePedidoRequest`:
  - `clienteId` (obligatorio, debe existir).
  - `categoriaId` (obligatorio, debe existir y estar activa).
  - `tipoProductoId` (obligatorio, debe pertenecer a la categoría y estar activo).
  - `fechaInicio` (LocalDate).
  - `fechaEstimadaEntrega` (LocalDate, validación: debe ser posterior o igual a `fechaInicio`).
  - `precio` (BigDecimal, validación: debe ser $\ge 0$).
  - `descripcion` (texto descriptivo de la prenda).
  - `notas` (opcional).
  - `medidas` (lista opcional de `CreateMedidaRequest` tomadas al crear el pedido).
- `UpdatePedidoRequest`: modificación de fechas, descripción, precio, categoría, tipo y notas (mientras el pedido no esté entregado).
- `CambiarEstadoPedidoRequest`:
  - `nuevoEstado` (`EstadoPedido`: `EN_PROCESO`, `LISTO_PARA_ENTREGAR`, `ENTREGADO`).
  - `motivoONota` (explicación del cambio o novedades).
- `PedidoDTO`: respuesta completa con información del cliente embebida/descriptiva, categoría, tipo, estado actual, fechas y lista de medidas.
- `PedidoResumenDTO`: respuesta ligera para listados y grillas frontend con datos clave para alto rendimiento.

#### Paso 5.2: Generador de Código Único de Pedido
- Implementar algoritmo determinista para generar el código legible de pedido:
  - Formato: `PED-YYYY-XXXX` (ejemplo: `PED-2026-0001`), generado a partir del año en curso y correlativo consecutivo para facilitar la búsqueda manual por parte del taller.

#### Paso 5.3: Lógica de Negocio y Servicio (`PedidoService`)
- **Regla 1 — Estado Inicial**: Todo pedido nace obligatoriamente en `EN_PROCESO`.
- **Regla 2 — Validación Temporal**: `fechaEstimadaEntrega` $\ge$ `fechaInicio`.
- **Regla 3 — Precio Válido**: `precio` $\ge 0$.
- **Regla 4 — Trazabilidad Automática**: Al crear un pedido o al cambiar su estado, se inserta automáticamente un registro en `HistorialEstado` con el usuario que ejecutó la acción, la fecha y hora, y el motivo/nota.
- **Regla 5 — Fecha de Entrega Real**: Cuando el estado cambia a `ENTREGADO`, el sistema actualiza automáticamente el campo `fechaEntregaReal = LocalDate.now()`. Si regresa a otro estado previo por rectificación, se limpia la fecha de entrega real.
- **Regla 6 — Gestión de Medidas**: Métodos para consultar, agregar, actualizar y remover medidas individuales o en lote de un pedido.
- **Regla 7 — Búsqueda y Filtros Combinados**: Consulta paginada filtrando por:
  - Estado del pedido (`EN_PROCESO`, `LISTO_PARA_ENTREGAR`, `ENTREGADO`).
  - Cliente (`clienteId`).
  - Categoría (`categoriaId`).
  - Término de búsqueda (por código de pedido o nombre de cliente).
  - Paginación (`page`, `size`, ordenamiento por fecha).

#### Paso 5.4: Controlador REST (`PedidoController`)
- `GET /api/pedidos`: Búsqueda avanzada paginada con todos los filtros anteriores.
- `GET /api/pedidos/{id}`: Detalle completo de un pedido con sus medidas e historial de estados.
- `POST /api/pedidos`: Registro de nuevo pedido (incluyendo sus medidas iniciales en una única transacción atómica).
- `PUT /api/pedidos/{id}`: Actualización de datos generales del pedido.
- `PATCH /api/pedidos/{id}/estado`: Cambio de estado (`EN_PROCESO` $\rightarrow$ `LISTO_PARA_ENTREGAR` $\rightarrow$ `ENTREGADO`) registrando historial y usuario autenticado.
- `GET /api/pedidos/{id}/historial`: Lista cronológica de cambios de estado del pedido.
- `POST /api/pedidos/{id}/medidas`: Agregar medidas adicionales.
- `DELETE /api/pedidos/{id}`: Eliminación controlada de pedido.

#### Paso 5.5: Pruebas Automatizadas de la Fase 5
- Pruebas unitarias de `PedidoServiceTest` (reglas de negocio, generación de código, transiciones y validaciones).
- Pruebas de integración de `PedidoControllerTest` con MockMvc (flujos de creación, cambio de estado, respuestas de error ante fechas incongruentes o precios negativos).

---

### 📋 FASE 6: Dashboard y Métricas de Negocio (Planificada)

El objetivo es proveer endpoints analíticos consolidados para que el frontend pueda construir tableros de control y resúmenes ejecutivos en una sola llamada de red sin sobrecargar la base de datos.

#### Paso 6.1: DTOs del Dashboard
- `DashboardDTO`:
  - `totalPedidosActivos`: pedidos en estado `EN_PROCESO`.
  - `totalPedidosListos`: pedidos en estado `LISTO_PARA_ENTREGAR`.
  - `totalPedidosEntregadosMes`: pedidos entregados en el mes actual.
  - `ingresosMesActual`: suma acumulada de precios de pedidos del mes.
  - `totalClientes`: número total de clientes registrados.
  - `pedidosProximosAEntregar`: lista de pedidos con fecha estimada en los próximos 7 días que aún no estén entregados.
  - `pedidosAtrasados`: pedidos con fecha estimada ya vencida y aún no entregados.
  - `distribucionPorCategoria`: conteo de pedidos agrupados por categoría.

#### Paso 6.2: Consultas Agregadas en Repositorios
- Métodos JPQL optimizados en `PedidoRepository` y `ClienteRepository` para sumas y conteos directos a nivel SQL.

#### Paso 6.3: Servicio y Controlador (`DashboardService` y `DashboardController`)
- Endpoint: `GET /api/dashboard`: Retorna el conjunto completo de KPIs para la vista principal del taller.
- Pruebas unitarias y de integración del módulo analítico.

---

### ✅ FASE 7: Preparación para Producción, Docker y CI/CD (Completada)

El objetivo es dejar el backend listo para despliegue en cualquier servidor, nube o entorno local mediante contenedores reproducibles.

#### Paso 7.1: Containerización con Docker
- Creación de `Dockerfile` multi-stage:
  - Etapa 1: Build de la aplicación con Maven Wrapper y JDK.
  - Etapa 2: Imagen ligera de ejecución (JRE) optimizada en tamaño y seguridad.
- Creación de `docker-compose.yml`:
  - Servicio 1: Base de datos **PostgreSQL 16**.
  - Servicio 2: Backend Spring Boot configurado para conectarse al contenedor de PostgreSQL con reinicio automático y healthchecks.

#### Paso 7.2: Variables de Entorno y Perfiles de Producción
- Consolidación del archivo `.env.example` con todas las variables requeridas:
  - `PORT`, `SPRING_PROFILES_ACTIVE`.
  - `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`.
  - `JWT_SECRET`, `JWT_EXPIRATION_MS`.
  - `CORS_ALLOWED_ORIGINS`.

#### Paso 7.3: Validación de Documentación OpenAPI / Swagger
- Verificación de que la especificación OpenAPI (`/v3/api-docs`) describa fielmente todos los endpoints, esquemas de solicitud/respuesta y códigos HTTP de error (`400`, `401`, `403`, `404`).
- Documentación de ejemplos de requests JSON y respuestas tipo para facilitar la integración directa por los desarrolladores frontend.

---

## 🔒 Matriz de Seguridad y Roles del Backend

Dado que el sistema está diseñado para un **único operador administrador**, la matriz se simplifica garantizando máxima protección:

| Recurso / Ruta | Métodos HTTP | Rol Requerido | Descripción |
|---|---|---|---|
| `/api/auth/login` | `POST` | Público | Autenticación con email y password. Retorna token JWT. |
| `/api/health` | `GET` | Público | Healthcheck para monitoreo del servicio. |
| `/v3/api-docs/**`, `/swagger-ui/**` | `GET` | Público | Documentación interactiva de la API. |
| `/api/usuarios/**` | Todos (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) | `ROLE_ADMIN` | Gestión de cuentas de usuario. |
| `/api/clientes/**` | Todos (`GET`, `POST`, `PUT`, `DELETE`) | `ROLE_ADMIN` | Gestión y búsqueda de clientes. |
| `/api/categorias/**` | Todos (`GET`, `POST`, `PUT`, `DELETE`) | `ROLE_ADMIN` | Catálogo de categorías con soft-delete. |
| `/api/tipos-producto/**` | Todos (`GET`, `POST`, `PUT`, `DELETE`) | `ROLE_ADMIN` | Catálogo de tipos de producto con soft-delete. |
| `/api/pedidos/**` | Todos (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) | `ROLE_ADMIN` | Flujo central de pedidos, medidas y trazabilidad. |
| `/api/dashboard` | `GET` | `ROLE_ADMIN` | Métricas y consolidado de negocio. |

---

## 🎯 Criterios de Aceptación Globales para el Backend
1. **Compilación y Tests**: Todo commit debe compilar con `mvn test` con 100% de tests exitosos.
2. **Sin fuga de entidades**: Ningún controlador expone directamente entidades JPA; siempre se manejan DTOs con validaciones `@Valid`.
3. **Manejo uniforme de errores**: Errores 400 (reglas de negocio y validación), 401 (sin token/inválido), 403 (permiso insuficiente) y 404 (recurso no encontrado) retornan siempre el esquema estándar `ApiErrorResponse`.
4. **Integridad Referencial**: Los catálogos no sufren borrado físico para evitar inconsistencias con pedidos históricos.
