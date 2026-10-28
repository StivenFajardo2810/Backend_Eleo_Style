# Informe de cambios — Módulo de inventario

## Objetivo

Se agregó un módulo de inventario independiente de los pedidos. El inventario representa las prendas que existen físicamente en el negocio y no modifica ni descuenta existencias de los pedidos.

## Estructura creada

### Producción

```text
src/main/java/com/eleostyle/api/modules/inventario/
├── controller/
│   └── InventarioController.java
├── service/
│   └── InventarioService.java
├── repository/
│   └── PrendaInventarioRepository.java
├── entity/
│   ├── EstadoInventario.java
│   └── PrendaInventario.java
└── dto/
    ├── ActualizarStockRequest.java
    ├── CreatePrendaInventarioRequest.java
    ├── PrendaInventarioDTO.java
    └── UpdatePrendaInventarioRequest.java
```

### Pruebas

```text
src/test/java/com/eleostyle/api/modules/inventario/
├── controller/
│   └── InventarioControllerTest.java
└── service/
    └── InventarioServiceTest.java
```

## Modelo de datos

La entidad principal es `PrendaInventario`, almacenada en la tabla `inventario_prendas`.

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---:|---|
| `id` | Long | Sí | Identificador interno |
| `referencia` | String | Sí | Código único de la prenda, máximo 50 caracteres |
| `nombre` | String | Sí | Nombre de la prenda, máximo 150 caracteres |
| `categoriaId` | Long | No | Referencia opcional a una categoría existente |
| `tipoProductoId` | Long | No | Referencia opcional a un tipo de producto existente |
| `talla` | String | No | Talla, máximo 30 caracteres |
| `color` | String | No | Color, máximo 50 caracteres |
| `cantidad` | Integer | Sí | Existencia actual, mínimo 0 |
| `precioVenta` | BigDecimal | Sí | Precio de venta, mínimo 0 |
| `estado` | Enum | Sí | Estado actual de la prenda |
| `descripcion` | String | No | Descripción, máximo 500 caracteres |
| `fechaCreacion` | DateTime | Sí | Fecha de creación |
| `fechaActualizacion` | DateTime | Sí | Fecha de última actualización |

## Estados disponibles

```text
DISPONIBLE
RESERVADA
VENDIDA
INACTIVA
```

El estado inicial de una prenda nueva es `DISPONIBLE`.

## API para frontend

Todas las rutas requieren autenticación JWT y actualmente están restringidas a usuarios con rol `ROLE_ADMIN`.

El frontend debe enviar el token en:

```http
Authorization: Bearer <token>
```

### Listar inventario

```http
GET /api/inventario
```

Query params opcionales:

```text
estado=DISPONIBLE
termino=vestido
```

Ejemplos:

```http
GET /api/inventario?estado=DISPONIBLE
GET /api/inventario?termino=REF-001
GET /api/inventario?estado=DISPONIBLE&termino=vestido
```

Respuesta: `200 OK` con una lista de `PrendaInventarioDTO`.

### Obtener por ID

```http
GET /api/inventario/{id}
```

### Obtener por referencia

```http
GET /api/inventario/referencia/{referencia}
```

### Crear prenda

```http
POST /api/inventario
Content-Type: application/json
```

Payload mínimo:

```json
{
  "referencia": "REF-001",
  "nombre": "Vestido azul",
  "cantidad": 3,
  "precioVenta": 250000.00
}
```

Payload completo:

```json
{
  "referencia": "REF-001",
  "nombre": "Vestido azul de gala",
  "categoriaId": 1,
  "tipoProductoId": 2,
  "talla": "M",
  "color": "Azul rey",
  "cantidad": 3,
  "precioVenta": 250000.00,
  "descripcion": "Vestido disponible para venta inmediata"
}
```

Respuesta: `201 Created`.

### Actualizar prenda

```http
PUT /api/inventario/{id}
Content-Type: application/json
```

Utiliza el mismo formato del payload de creación. La referencia continúa siendo obligatoria y debe seguir siendo única.

### Actualizar stock

```http
PATCH /api/inventario/{id}/stock
Content-Type: application/json
```

Payload:

```json
{
  "cantidad": 8
}
```

Este endpoint establece la cantidad absoluta actual. No suma ni resta automáticamente.

Si una prenda estaba `INACTIVA` y se actualiza con una cantidad mayor que cero, vuelve a `DISPONIBLE`.

### Desactivar prenda

```http
DELETE /api/inventario/{id}
```

Respuesta: `204 No Content`.

No elimina físicamente el registro. Cambia su estado a `INACTIVA`.

## Respuesta del inventario

Ejemplo:

```json
{
  "id": 1,
  "referencia": "REF-001",
  "nombre": "Vestido azul",
  "categoriaId": 1,
  "categoriaNombre": "Vestidos",
  "tipoProductoId": 2,
  "tipoProductoNombre": "Vestido de gala",
  "talla": "M",
  "color": "Azul rey",
  "cantidad": 3,
  "precioVenta": 250000.00,
  "estado": "DISPONIBLE",
  "descripcion": "Vestido disponible para venta inmediata",
  "fechaCreacion": "2026-10-09T15:00:00",
  "fechaActualizacion": "2026-10-09T15:00:00"
}
```

## Validaciones y reglas actuales

- `referencia`, `nombre`, `cantidad` y `precioVenta` son obligatorios.
- `cantidad` no puede ser negativa.
- `precioVenta` no puede ser negativo.
- La referencia debe ser única, sin distinguir mayúsculas y minúsculas.
- Las categorías y tipos de producto son opcionales.
- Si se envía una categoría, debe estar activa.
- Si se envía un tipo de producto, debe estar activo.
- Si se envían categoría y tipo de producto, ambos deben pertenecer a la misma categoría.
- No se puede modificar el stock de una prenda con estado `VENDIDA`.
- `DELETE` realiza desactivación lógica.
- El módulo no está conectado al flujo de pedidos.

## Integración recomendada en frontend

Crear un servicio independiente, por ejemplo:

```text
services/inventarioService.ts
```

Funciones sugeridas:

```typescript
listarInventario(estado?: EstadoInventario, termino?: string)
obtenerPrenda(id: number)
obtenerPorReferencia(referencia: string)
crearPrenda(payload: CrearPrendaInventarioRequest)
actualizarPrenda(id: number, payload: ActualizarPrendaInventarioRequest)
actualizarStock(id: number, cantidad: number)
desactivarPrenda(id: number)
```

Vistas sugeridas:

```text
/inventario                 Lista, búsqueda y filtros
/inventario/nuevo           Formulario de registro
/inventario/:id             Detalle y edición
```

La tabla puede mostrar como mínimo:

```text
Referencia | Nombre | Talla | Color | Cantidad | Precio | Estado | Acciones
```

Para el formulario se recomienda validar en cliente los mismos campos requeridos antes de enviar la solicitud.

## Pruebas realizadas

Se agregaron pruebas unitarias para el servicio y el controlador. Se ejecutó la suite completa con:

```bash
./mvnw.cmd test -q
```

Resultado confirmado:

```text
15 clases de prueba ejecutadas
0 fallos
0 errores
```

## Próximas mejoras posibles

Estas funciones todavía no están implementadas:

1. Historial de movimientos de inventario.
2. Operaciones de entrada, salida, reserva y venta con auditoría.
3. Paginación en el listado.
4. Carga de imágenes.
5. Permisos específicos para `ROLE_OPERARIO`.
6. Integración con ventas o pedidos.
7. Alertas de bajo inventario.

## Contexto para continuar en otra sesión

El siguiente trabajo debe comenzar revisando este informe y los archivos del módulo:

```text
src/main/java/com/eleostyle/api/modules/inventario/
src/test/java/com/eleostyle/api/modules/inventario/
```

El backend ya compila y las pruebas actuales pasan. El frontend debe tratar el inventario como un módulo separado de pedidos y consumir la API mediante JWT.
