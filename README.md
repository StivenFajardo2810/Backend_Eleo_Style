# Eleo Style — API de Gestión de Taller & Confección sobre Medida

Sistema centralizado de órdenes de confección, toma de medidas anatómicas y seguimiento de producción en tiempo real.

Diseñado para talleres de sastrería, modistería y alta costura que coordinan pedidos en papel o planillas sueltas, perdiendo trazabilidad entre lo pactado con el cliente, el avance en taller y las fechas de entrega.

---

## Cómo correrlo

```bash
# 1. Clonar el repositorio
git clone https://github.com/StivenFajardo2810/Backend_Eleo_Style.git && cd Backend_Eleo_Style

# 2. Iniciar la base de datos (PostgreSQL 16)
docker compose up -d

# 3. Arrancar la API
./mvnw spring-boot:run
```

> **¿No tienes Docker instalado?** Corre directamente en memoria sin configurar nada:  
> `./mvnw spring-boot:run -Dspring-boot.run.profiles=local`

- **API lista en:** `http://localhost:8080`
- **Documentación Swagger interactiva:** `http://localhost:8080/swagger-ui.html`
- **Credenciales semilla incluidas:**  
  - Administrador: `admin@eleostyle.com` / `Admin123*`  
  - Operario de Taller: `operario@eleostyle.com` / `Operario123*`  
  *(Carga automáticamente 4 clientes y 4 pedidos de muestra con medidas anatómicas y estados de prueba).*

---

## Vista previa & Endpoints

Una vez encendido, puedes probar todos los endpoints desde la interfaz visual de **Swagger UI** (`/swagger-ui.html`):

- `POST /api/auth/login` — Autenticación y expedición de Bearer JWT.
- `GET /api/dashboard` — Métricas de órdenes en proceso, entregas próximas e ingresos del mes.
- `GET /api/pedidos` — Consulta paginada con filtros multicriterio (término, estado, categoría y rango de fechas).
- `PATCH /api/pedidos/{id}/estado` — Máquina de estados (`EN_PROCESO` ➔ `LISTO_PARA_ENTREGAR` ➔ `ENTREGADO`) con auditoría inmutable de quién y cuándo lo cambió y notificación automática por correo electrónico al cliente (`EmailService` asíncrono).
- `GET /api/pedidos/consulta-publica?contacto=` — Endpoint público para que el cliente consulte su perfil y todos sus pedidos (pendientes, próximos a terminar, listos y entregados) mediante celular, correo o código.
- `POST /api/pedidos/{id}/medidas` — Registro y edición de medidas corporales tomadas al cliente.
- `GET /api/clientes` y `GET /api/categorias` — Catálogos maestros y directorio de clientes.

---

## Decisiones técnicas y arquitectura

- **Java 25 + Spring Boot 4:** Elegido por robustez en transacciones de negocio, tipado fuerte y concurrencia optimizada.
- **PostgreSQL 16 + Hibernate / JPA:** PostgreSQL garantiza integridad referencial estricta en relaciones de pedidos, medidas y auditoría. Se implementó `JpaSpecificationExecutor` en lugar de consultas SQL fijas para construir búsquedas dinámicas sin fallos por parámetros nulos.
- **Seguridad sin estado (Stateless JWT con JJWT 0.12 + BCrypt):** No mantiene sesiones en memoria en el servidor, permitiendo escalabilidad horizontal y comunicación segura y desacoplada con el frontend en React.
- **Perfil local con base de datos H2:** Permite levantar y evaluar todo el sistema en 5 segundos con un solo comando sin lidiar con instalaciones de bases de datos externas.
- **Diseño orientado al dominio modular:** Cada paquete (`cliente`, `pedido`, `catalogo`, `usuario`, `dashboard`) aísla sus controladores, entidades, DTOs y reglas de negocio, evitando acoplamientos innecesarios.

---

## Contexto del proyecto

Desarrollado como solución práctica de portafolio fullstack para digitalizar el flujo operativo real de talleres de confección y alta costura.
