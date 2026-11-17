# Desplegar Backend Eleo Style en Render

Este proyecto es una API Spring Boot con Java 25, PostgreSQL y autenticación JWT. La forma más estable de desplegarlo en Render es usando el runtime **Docker**, porque el `pom.xml` requiere Java 25.

## 1. Preparar el repositorio

Render necesita encontrar un `Dockerfile` en la raíz del repositorio. Crea un archivo llamado `Dockerfile` junto a `pom.xml` con este contenido:

```dockerfile
FROM eclipse-temurin:25-jdk AS build

WORKDIR /app
COPY . .

RUN chmod +x mvnw && ./mvnw clean package -DskipTests

FROM eclipse-temurin:25-jre

WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

ENV JAVA_OPTS=""
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
```

Después, sube el archivo al repositorio:

```bash
git add Dockerfile DEPLOY_RENDER.md
git commit -m "docs: agregar despliegue en Render"
git push origin main
```

Si tu rama principal se llama `master`, reemplaza `main` por `master`.

## 2. Crear PostgreSQL en Render

1. Entra a [Render Dashboard](https://dashboard.render.com/).
2. Selecciona **New > PostgreSQL**.
3. Ponle un nombre, por ejemplo `eleo-style-db`.
4. Selecciona la misma región que usarás para la API.
5. Crea la base de datos y espera a que esté disponible.
6. En la pestaña **Connect**, copia los datos de la conexión interna: host, puerto, base de datos, usuario y contraseña.

Para una API alojada en Render, usa la conexión **Internal**. Es privada, evita salir a Internet y normalmente no necesita `sslmode=require`.

## 3. Crear el Web Service

1. En Render selecciona **New > Web Service**.
2. Conecta GitHub y el repositorio `Backend_Eleo_Style`.
3. Configura estos valores:

| Campo | Valor |
|---|---|
| Runtime | `Docker` |
| Branch | `main` o la rama que uses |
| Region | La misma de PostgreSQL |
| Dockerfile Path | `./Dockerfile` |
| Plan | Free para pruebas, o el plan requerido para producción |
| Health Check Path | `/api/health` |

No hace falta configurar un Build Command ni un Start Command: Docker ejecutará el `ENTRYPOINT` del archivo.

## 4. Configurar las variables de entorno

En el Web Service entra a **Environment > Environment Variables** y agrega:

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` para el primer despliegue, luego `prod` |
| `DB_URL` | `jdbc:postgresql://HOST_INTERNO:5432/NOMBRE_BD` |
| `DB_USER` | Usuario de PostgreSQL de Render |
| `DB_PASSWORD` | Contraseña de PostgreSQL de Render |
| `JWT_SECRET` | Una clave aleatoria de al menos 32 caracteres |
| `JWT_EXPIRATION_MS` | `86400000` |
| `CORS_ALLOWED_ORIGINS` | URL pública del frontend, por ejemplo `https://mi-frontend.onrender.com` |

Reemplaza `HOST_INTERNO` y `NOMBRE_BD` con los valores reales de la pestaña **Connect**. `DB_URL` debe empezar por `jdbc:postgresql://`; no pegues directamente una URL de Render que empiece por `postgres://`.

Render define automáticamente `PORT`. La aplicación ya está preparada para leerlo con `${PORT:8080}`, así que no debes fijar `PORT=8080` manualmente.

Para generar una clave JWT en PowerShell puedes usar:

```powershell
[Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Maximum 256 }))
```

No subas `.env` a GitHub ni copies sus secretos en el tutorial. Las variables de Render quedan guardadas en la configuración del servicio.

## 5. Primer despliegue y creación de tablas

El perfil `prod` usa `spring.jpa.hibernate.ddl-auto=validate`, por lo que exige que las tablas ya existan. Como este proyecto todavía no incluye migraciones Flyway/Liquibase, haz la primera inicialización así:

1. Despliega una primera vez con `SPRING_PROFILES_ACTIVE=dev`.
2. Espera a que termine correctamente. El perfil `dev` crea o actualiza las tablas.
3. Comprueba `https://TU-SERVICIO.onrender.com/api/health`.
4. En **Environment**, cambia `SPRING_PROFILES_ACTIVE` a `prod`.
5. Selecciona **Save, rebuild, and deploy**.

El `DataInitializer` crea los usuarios y datos de ejemplo solamente cuando las tablas están vacías. Las credenciales iniciales incluidas por el proyecto son:

```text
Administrador: admin@eleostyle.com / Admin123*
Operario:     operario@eleostyle.com / Operario123*
```

Cámbialas después del primer acceso. No uses esas credenciales en una instalación pública.

## 6. Verificar que quedó funcionando

Abre estas URLs sustituyendo `TU-SERVICIO` por el subdominio asignado por Render:

```text
https://TU-SERVICIO.onrender.com/api/health
https://TU-SERVICIO.onrender.com/swagger-ui.html
https://TU-SERVICIO.onrender.com/v3/api-docs
```

La primera debe responder un JSON con `"status":"UP"`. Para probar el login desde Swagger usa `POST /api/auth/login`; después copia el JWT y pulsa **Authorize** para probar los endpoints protegidos.

## 7. Errores comunes

### `Port scan timeout` o error 502

Confirma que `PORT` no está sobrescrito y revisa los logs. Render requiere que el servicio escuche en el puerto indicado por `PORT`; este backend ya lo hace desde `application.yml`.

### `Unable to determine a suitable driver` o error de conexión JDBC

Revisa que `DB_URL` tenga el formato:

```text
jdbc:postgresql://host:5432/base_de_datos
```

### `Schema-validation: missing table`

La base de datos aún no tiene tablas. Cambia temporalmente `SPRING_PROFILES_ACTIVE` a `dev`, despliega, y después vuelve a `prod`.

### Error de CORS desde el frontend

Agrega la URL exacta del frontend en `CORS_ALLOWED_ORIGINS`, incluyendo `https://` y sin una barra final. Si hay varios frontends, sepáralos por comas.

### El servicio gratuito parece apagarse

El plan Free puede suspender servicios inactivos. La primera petición después de un periodo sin tráfico puede tardar unos segundos.

## Referencias oficiales

- [Web Services de Render](https://render.com/docs/web-services)
- [Variables de entorno y secretos](https://render.com/docs/configure-environment-variables)
- [Crear y conectar PostgreSQL en Render](https://render.com/docs/postgresql-creating-connecting)
- [Conexiones internas y externas de PostgreSQL](https://render.com/tutorials/postgres-on-render/connection-strings)
