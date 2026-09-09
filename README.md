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
