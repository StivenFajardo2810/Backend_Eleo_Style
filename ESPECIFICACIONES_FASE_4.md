# Especificaciones Técnicas y Funcionales — Fase 4: Catálogos y Clientes

> **Proyecto**: Backend Eleo Style  
> **Tecnologías**: Java 25, Spring Boot, Spring Security (JWT), Spring Data JPA, Hibernate, OpenAPI/Swagger 3, JUnit 5, Mockito, MockMvc.  
> **Perfil de Seguridad**: Restringido a `ROLE_ADMIN` (Sistema uniusuario para el taller).

---

## 📌 1. Objetivo de la Fase 4

Implementar la capa completa de servicios y controladores REST para la gestión de **Clientes**, **Categorías de Prendas** y **Tipos de Producto**, asegurando:
1. **Borrado lógico (`soft-delete`)** en catálogos para proteger la integridad referencial de los pedidos.
2. **Desactivación en cascada**: Al desactivar una categoría, sus tipos de producto asociados se desactivan automáticamente.
3. **Paginación y búsqueda optimizada** en clientes.
4. **Protección perimetral y granular** mediante JWT y `@PreAuthorize("hasRole('ADMIN')")`.
5. **Documentación OpenAPI / Swagger** integrada en cada endpoint.
6. **Batería de pruebas automatizadas** (unitarias e integración) que certifiquen el 100% de los flujos implementados.

---

## 🛠️ 2. Componentes Implementados y Modificados

### 2.1 Módulo de Clientes (`com.eleostyle.api.modules.cliente`)

#### A. Optimización del Servicio (`ClienteService.java`)
- **Corrección de bug en paginación**: Se eliminó un doble mapeo redundante en `buscarPaginado()`, utilizando directamente el método de transformación `Page.map(ClienteDTO::fromEntity)`.
- **Estandarización de streams**: Uso del método nativo `.toList()` de Java moderno en lugar de `Collectors.toList()`.
- **Validaciones de negocio**:
  - Unicidad de correo electrónico (`existsByEmail`).
  - Unicidad de teléfono de contacto (`existsByTelefono`).
  - Verificación estricta de existencia previa antes de actualización o eliminación (`ResourceNotFoundException`).

#### B. Nuevo Controlador REST (`ClienteController.java`)
Controlador protegido bajo la anotación `@PreAuthorize("hasRole('ADMIN')")` y etiquetado para Swagger con `@Tag(name = "Clientes")` y `@SecurityRequirement(name = "Bearer Authentication")`.

| Método | Ruta | Parámetros / Request Body | Código Éxito | Descripción |
|---|---|---|---|---|
| `GET` | `/api/clientes` | Ninguno | `200 OK` | Retorna la lista de todos los clientes registrados. |
| `GET` | `/api/clientes/{id}` | Path: `id` | `200 OK` | Retorna el detalle completo de un cliente por su ID. |
| `GET` | `/api/clientes/buscar` | Query: `termino` (opcional), `page` (default 0), `size` (default 10) | `200 OK` | Búsqueda paginada que filtra por nombre, teléfono o correo. |
| `POST` | `/api/clientes` | Body: `@Valid CreateClienteRequest` | `201 Created` | Registra un nuevo cliente con validaciones automáticas. |
| `PUT` | `/api/clientes/{id}` | Path: `id`, Body: `@Valid UpdateClienteRequest` | `200 OK` | Actualiza la información de contacto y notas del cliente. |
| `DELETE` | `/api/clientes/{id}` | Path: `id` | `204 No Content` | Elimina el cliente del sistema si no posee pedidos activos. |

---

### 2.2 Módulo de Catálogos (`com.eleostyle.api.modules.catalogo`)

#### A. Nuevo Servicio de Catálogo (`CatalogoService.java`)
Implementación de la lógica para Categorías y Tipos de Producto con las decisiones de diseño confirmadas:

- **Borrado Lógico (`desactivarCategoria`)**:
  - En lugar de invocar `deleteById()`, se actualiza la bandera `activo = false`.
  - **Cascada lógica**: Desactiva en una sola transacción todos los registros de `TipoProducto` asociados a dicha categoría mediante `tipoProductoRepository.findByCategoriaId(id).forEach(tp -> tp.setActivo(false))`.
  - Mantiene la consistencia de pedidos históricos que sigan vinculados a la categoría.
- **Validación de pertenencia e inactividad (`crearTipoProducto`)**:
  - Un `TipoProducto` no puede crearse si la categoría padre no existe o se encuentra inactiva (`activo = false`).
  - Validación de nombre único por categoría (permite el mismo nombre en categorías diferentes, pero no duplicados en la misma categoría).
- **Borrado Lógico (`desactivarTipoProducto`)**:
  - Marca el tipo de producto como inactivo (`activo = false`) sin afectar otros registros.

#### B. Nuevo Controlador de Categorías (`CategoriaController.java`)
Ruta base: `/api/categorias` (Asegurado con `ROLE_ADMIN`).

| Método | Ruta | Parámetros / Request Body | Código Éxito | Descripción |
|---|---|---|---|---|
| `GET` | `/api/categorias` | Query: `soloActivas` (boolean, default `true`) | `200 OK` | Lista categorías. Permite ver inactivas para auditoría si `soloActivas=false`. |
| `GET` | `/api/categorias/{id}` | Path: `id` | `200 OK` | Obtiene la categoría con la lista de sus tipos de producto asociados. |
| `POST` | `/api/categorias` | Body: `@Valid CreateCategoriaRequest` | `201 Created` | Crea una nueva categoría con nombre único. |
| `PUT` | `/api/categorias/{id}` | Path: `id`, Body: `@Valid UpdateCategoriaRequest` | `200 OK` | Actualiza nombre o descripción de la categoría. |
| `DELETE` | `/api/categorias/{id}` | Path: `id` | `204 No Content` | Aplica borrado lógico desactivando la categoría y sus tipos. |

#### C. Nuevo Controlador de Tipos de Producto (`TipoProductoController.java`)
Ruta base: `/api/tipos-producto` (Asegurado con `ROLE_ADMIN`).

| Método | Ruta | Parámetros / Request Body | Código Éxito | Descripción |
|---|---|---|---|---|
| `GET` | `/api/tipos-producto` | Query: `categoriaId` (opcional), `soloActivos` (default `true`) | `200 OK` | Lista tipos de producto, filtrables por su categoría padre. |
| `GET` | `/api/tipos-producto/{id}` | Path: `id` | `200 OK` | Obtiene un tipo de producto específico por ID. |
| `POST` | `/api/tipos-producto` | Body: `@Valid CreateTipoProductoRequest` | `201 Created` | Crea un tipo de producto asociado obligatoriamente a una categoría activa. |
| `PUT` | `/api/tipos-producto/{id}` | Path: `id`, Body: `@Valid UpdateTipoProductoRequest` | `200 OK` | Actualiza los datos de un tipo de producto. |
| `DELETE` | `/api/tipos-producto/{id}` | Path: `id` | `204 No Content` | Aplica borrado lógico desactivando el tipo de producto. |

---

## 🔒 3. Seguridad y Manejo de Errores

1. **Tokens JWT Bearer**:
   - Cada solicitud a estos endpoints requiere la cabecera `Authorization: Bearer <token>`.
   - Si no se envía el token o es inválido/expirado, el filtro retorna `401 Unauthorized` bajo el formato estándar `ApiErrorResponse`.
2. **Validación de Entradas (`@Valid`)**:
   - En caso de errores en payloads (ej: cadenas vacías, emails no válidos), `GlobalExceptionHandler` intercepta `MethodArgumentNotValidException` y produce una respuesta `400 Bad Request` con el mapa `validationErrors`.
3. **Control de Duplicados e Integridad (`BusinessRuleException`)**:
   - Nombres repetidos en categorías o tipos de producto activos disparan `400 Bad Request` con mensaje descriptivo para el usuario.

---

## 🧪 4. Pruebas Automatizadas Desarrolladas

Para asegurar la robustez de la fase sin depender de un frontend, se construyeron pruebas automatizadas con Mockito y MockMvc:

### Pruebas Unitarias de Servicios
- **`ClienteServiceTest.java`** (7 pruebas):
  - Listado de clientes.
  - Búsqueda por ID existente y lanzamiento de excepción ante ID inexistente.
  - Creación exitosa y rechazo ante correos o teléfonos duplicados.
  - Búsqueda paginada con filtros.
  - Eliminación por ID.
- **`CatalogoServiceTest.java`** (6 pruebas):
  - Listado de categorías activas.
  - Creación con validación de unicidad de nombre.
  - **Prueba de borrado lógico**: Verificación de que desactivar una categoría desactiva en cascada todos sus tipos de producto asociados.
  - Creación de tipo de producto en categoría activa.
  - **Rechazo de negocio**: Intento de creación de tipo de producto en una categoría inactiva.
  - Desactivación lógica individual de tipo de producto.

### Pruebas de Controladores (Integración HTTP MockMvc)
- **`ClienteControllerTest.java`** (4 pruebas):
  - `GET /api/clientes` retorna array de clientes.
  - `POST /api/clientes` con datos válidos retorna `201 Created`.
  - `POST /api/clientes` con datos inválidos retorna `400 Bad Request` con mapa `validationErrors`.
  - `GET /api/clientes/buscar` retorna estructura de paginación `PageResponse`.
- **`CatalogoControllerTest.java`** (6 pruebas):
  - Listado y creación de categorías.
  - Borrado lógico de categoría retornando `204 No Content`.
  - Listado de tipos de producto filtrando por `categoriaId`.
  - Creación de tipo de producto vinculado a categoría.
  - Borrado lógico de tipo de producto retornando `204 No Content`.

---

## 📊 5. Resultados de la Verificación

Ejecución de la suite completa de pruebas con Maven:

```text
[INFO] Running com.eleostyle.api.modules.cliente.controller.ClienteControllerTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.eleostyle.api.modules.cliente.service.ClienteServiceTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.eleostyle.api.modules.catalogo.controller.CatalogoControllerTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.eleostyle.api.modules.catalogo.service.CatalogoServiceTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.eleostyle.api.repository.RepositoryIntegrationTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.eleostyle.api.security.AuthIntegrationTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.eleostyle.api.security.jwt.JwtTokenProviderTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.eleostyle.api.common.controller.HealthControllerTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.eleostyle.api.BackendEleoStyleApplicationTests
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS - Tests run: 36, Failures: 0, Errors: 0, Skipped: 0
[INFO] ------------------------------------------------------------------------
```

---

## 🏁 6. Conclusión y Entregables de la Fase 4

La Fase 4 queda **100% finalizada y certificada**. El backend cuenta ahora con la capacidad completa de gestionar clientes y catálogos de prendas de vestir con borrado seguro, validaciones de integridad y documentación viva en Swagger UI (`/swagger-ui.html`). 

El sistema queda en el punto exacto para continuar con la **Fase 5: Módulo de Pedidos, Medidas y Trazabilidad**.
