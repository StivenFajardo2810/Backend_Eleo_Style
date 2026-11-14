# ✂️ Backend — Eleo Style (Sistema de Gestión de Pedidos & Atelier)

API REST robusta construida con **Spring Boot 4.0 (Java 25)** para la administración integral de órdenes de confección sobre medida, catálogo de prendas, catálogo de clientes, registro de medidas anatómicas, trazabilidad de producción y control de acceso con seguridad JWT.

---

## 🚀 Tecnologías Principales

- **Lenguaje:** Java 25
- **Framework:** Spring Boot 4.0.8
- **Persistencia:** Spring Data JPA / Hibernate ORM
- **Bases de Datos:** PostgreSQL 16 (Producción / Docker) y H2 Database (Memoria / Pruebas)
- **Seguridad:** Spring Security 6 + JJWT 0.12.6 (HMAC-SHA256) + BCrypt
- **Documentación Interactiva:** Springdoc OpenAPI 2.8.5 (Swagger UI v3)
- **Contenedores:** Docker & Docker Compose
- **Gestor de Construcción:** Apache Maven (Wrapper incluido)

---

## 📋 Módulos del Sistema

1. **Autenticación & Seguridad (`/api/auth` y `/api/usuarios`):**
   - Inicio de sesión con emisión de Tokens Bearer JWT.
   - Administración de usuarios con roles (`ROLE_ADMIN` y `ROLE_OPERARIO`).
   - Cifrado seguro de contraseñas con algoritmo BCrypt.
2. **Dashboard Ejecutivo (`/api/dashboard`):**
   - Métricas de producción en tiempo real (pedidos en proceso, listos y entregados).
   - Ingresos acumulados del mes y alertas tempranas de pedidos próximos a vencer o atrasados.
   - Distribución porcentual de confecciones por categoría textil.
3. **Gestión de Pedidos (`/api/pedidos`):**
   - Registro de órdenes con cliente, categoría, tipo de prenda, precio cotizado y cronograma.
   - Paginación dinámica y búsqueda multicriterio (por término, cliente, estado y fechas).
   - Máquina de estados: `EN_PROCESO` ➔ `LISTO_PARA_ENTREGAR` ➔ `ENTREGADO`.
   - Auditoría e historial inmutable de cambios de estado (`HistorialEstado`).
   - Captura y edición de medidas corporales por pedido (`MedidaPedido`).
4. **Directorio de Clientes (`/api/clientes`):**
   - CRUD completo de clientes con historial de órdenes y notas de patronaje.
5. **Catálogo de Confección (`/api/categorias` y `/api/tipos-producto`):**
   - Categorías matrices: *Prendas de Vestir*, *Disfraces y Temáticos*, *Uniformes*.
   - Tipos de producto específicos asociados a cada categoría.

---

## ⚙️ Variables de Entorno (`.env`)

Crea un archivo `.env` en la raíz del proyecto (puedes duplicar `.env.example`):

```env
# Servidor
PORT=8080
SPRING_PROFILES_ACTIVE=dev

# Base de Datos (PostgreSQL)
DB_HOST=localhost
DB_PORT=5432
DB_NAME=eleo_style_db
DB_USER=postgres
DB_PASSWORD=postgres

# Seguridad JWT (Clave HMAC-SHA256 de al menos 32 caracteres)
JWT_SECRET=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
JWT_EXPIRATION_MS=86400000

# CORS (Frontend Origins Permitidos)
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000,http://localhost:4200
```

---

## 🛠️ Puesta en Marcha

### Opción 1: Con PostgreSQL en Docker (Recomendado)

1. **Iniciar la base de datos en Docker:**
   ```powershell
   docker compose up -d
   ```
2. **Ejecutar el backend:**
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

### Opción 2: Ejecución Inmediata sin Docker (Base de Datos H2 en Memoria)

Ideal para pruebas rápidas de interfaz sin necesidad de contenedores:
```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
```
*(Consola H2 disponible en `http://localhost:8080/h2-console` con JDBC URL `jdbc:h2:mem:eleo_style_db` y usuario `sa`)*.

---

## 🔑 Credenciales Semilla por Defecto

Al arrancar la aplicación por primera vez con la base vacía, el componente `DataInitializer` creará automáticamente:

| Rol | Correo Electrónico | Contraseña |
| :--- | :--- | :--- |
| **Administrador** | `admin@eleostyle.com` | `Admin123*` |
| **Operario de Taller** | `operario@eleostyle.com` | `Operario123*` |

*Además, se poblarán automáticamente 4 clientes y 4 pedidos iniciales con sus medidas anatómicas correspondientes.*

---

## 📚 Documentación Interactiva (Swagger OpenAPI)

Una vez iniciado el servidor, accede desde tu navegador a:

- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI Schema (JSON):** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## 🗺️ Índice Técnico y Glosario

- Consulta el [PROJECT_INDEX.md](file:///c:/Users/stive/OneDrive/Documentos/GitHub/Backend_Eleo_Style/PROJECT_INDEX.md) para ver el mapa de todas las clases Java, entidades y repositorios.
- Consulta el [DICCIONARIO_DOCUMENTACION.md](file:///c:/Users/stive/OneDrive/Documentos/GitHub/Backend_Eleo_Style/DICCIONARIO_DOCUMENTACION.md) para comprender la arquitectura en capas, la máquina de estados y las reglas de negocio.
