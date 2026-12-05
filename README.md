# API Mil Sabores

API REST de la pastelería **Mil Sabores**: catálogo de productos, usuarios, pedidos y autenticación con JWT. Es el backend del frontend [`mil-sabores`](../mil-sabores) (React + Vite).

- Java 21 · Spring Boot 4 · Spring Security (JWT) · Spring Data JPA · MySQL 8.4 / H2
- Documentación interactiva con Swagger
- 88 pruebas de integración

## Requisitos

| Herramienta | Versión | Notas |
| --- | --- | --- |
| Java (JDK) | 21 | Maven no hace falta: el proyecto trae `./mvnw` |
| Docker | Cualquiera reciente | Solo para MySQL. Sin Docker se puede usar el perfil `h2` |

## Inicio rápido

### Opción A: con MySQL (los datos se conservan)

```bash
docker compose up -d          # levanta MySQL 8.4 en el puerto 3306
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run
```

### Opción B: sin instalar nada (H2 en memoria)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

Con H2 los datos se borran cada vez que se detiene el servidor.

Desde IntelliJ: ejecuta `ApiMilsaboresApplication`. Para usar H2, agrega la variable de entorno `SPRING_PROFILES_ACTIVE=h2` en la configuración de ejecución.

### Comprobar que funciona

| Qué | URL |
| --- | --- |
| Estado del servidor | http://localhost:8080/actuator/health → `{"status":"UP"}` |
| Swagger (documentación) | http://localhost:8080/swagger-ui.html |
| Catálogo | http://localhost:8080/api/productos |

### Datos iniciales

Al arrancar con la base vacía se cargan automáticamente **8 categorías**, **16 productos** y una cuenta de administrador:

| Correo | Contraseña |
| --- | --- |
| `admin@duoc.cl` | `admin123` |

Se pueden cambiar con `ADMIN_CORREO` y `ADMIN_PASSWORD` antes del primer arranque.

## Configuración

Copia `.env.example` como `.env` y ajusta los valores. El servidor lee `.env` desde la carpeta del proyecto al arrancar. También puedes definir las mismas variables en el sistema o en el IDE. El archivo `.env` no se sube a Git.

| Variable | Por defecto | Para qué |
| --- | --- | --- |
| `JWT_SECRET` | Aleatoria en cada arranque | Clave para firmar los tokens (32 caracteres o más). Sin ella, las sesiones se pierden al reiniciar |
| `DB_URL` | `jdbc:mysql://localhost:3306/milsabores?...` | Conexión a MySQL |
| `DB_USER` / `DB_PASSWORD` | `milsabores` / `milsabores` | Credenciales de MySQL (coinciden con `docker-compose.yml`) |
| `ADMIN_CORREO` / `ADMIN_PASSWORD` | `admin@duoc.cl` / `admin123` | Cuenta admin inicial |
| `CORS_ORIGINS` | `http://localhost:5173,http://localhost:4173` | Orígenes del frontend permitidos |
| `COOKIE_SECURE` | `false` | `true` en producción con HTTPS |
| `PORT` | `8080` | Puerto del servidor |
| `LOG_REQUESTS` | `INFO` | Log de cada petición HTTP (`OFF` para apagarlo) |
| `LOG_SQL` | `DEBUG` | SQL que ejecuta Hibernate (`OFF` para apagarlo) |
| `LOG_SQL_PARAMS` | `TRACE` | Valores de cada `?` del SQL. Incluye hashes: `OFF` en producción |

### Perfiles

| Perfil | Base de datos | Tablas |
| --- | --- | --- |
| `mysql` (por defecto) | MySQL | Se crean o actualizan solas (`ddl-auto=update`) y los datos se conservan |
| `h2` | H2 en memoria | Se crean al arrancar y se borran al detener |

## Usar la API

### Con Swagger

1. Abre http://localhost:8080/swagger-ui.html.
2. Ejecuta **POST /api/auth/login** con `{"correo":"admin@duoc.cl","contrasena":"admin123"}`.
3. Copia el `accessToken`, haz clic en **Authorize** y pégalo.
4. Ya puedes probar las rutas protegidas. El token dura 15 minutos.

La especificación OpenAPI en JSON está en http://localhost:8080/v3/api-docs (sirve para importarla en Postman).

### Con curl

```bash
# Login: guarda el token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"correo":"admin@duoc.cl","contrasena":"admin123"}' | sed -E 's/.*"accessToken":"([^"]+)".*/\1/')

# Ruta pública
curl 'http://localhost:8080/api/productos?q=torta'

# Ruta protegida
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/usuarios
```

### Autenticación

- **Access token** (JWT, 15 minutos): se envía en el header `Authorization: Bearer <token>`.
- **Refresh token** (7 días): viaja en la cookie `ms_refresh` (`HttpOnly`, `SameSite=Strict`). `POST /api/auth/refresh` entrega un token nuevo y rota la cookie. Si alguien reutiliza un refresh token ya usado, se cierran todas las sesiones de ese usuario.
- Contraseñas guardadas con BCrypt.

### Endpoints

| Método | Ruta | Acceso |
| --- | --- | --- |
| POST | `/api/auth/register` · `/login` · `/refresh` · `/logout` | Público |
| GET | `/api/productos` (`?q=`, `?categoriaId=`, `?incluirInactivos=true` solo ADMIN) | Público |
| GET | `/api/productos/{codigo}` · `/api/categorias` · `/api/categorias/{id}` | Público |
| POST · PUT · DELETE | `/api/productos/**` · `/api/categorias/**` | ADMIN |
| POST | `/api/pedidos` | Con sesión |
| GET | `/api/pedidos/mios` · `/api/pedidos/{id}` (solo los propios) | Con sesión |
| GET | `/api/pedidos?estado=` | ADMIN |
| PATCH · DELETE | `/api/pedidos/{id}/estado` · `/api/pedidos/{id}` | ADMIN |
| GET · PUT | `/api/usuarios/me` | Con sesión |
| GET · POST · PUT · DELETE | `/api/usuarios/**` | ADMIN |

Todos los errores tienen el mismo formato:

```json
{ "status": 400, "mensaje": "Hay datos inválidos en la solicitud.", "errores": { "run": "El RUN no es válido." }, "timestamp": "..." }
```

### Reglas principales

- RUN chileno con dígito verificador; correos `@duoc.cl`, `@profesor.duoc.cl` o `@gmail.com`; contraseña de 4 a 10 caracteres; la comuna debe pertenecer a la región.
- Los precios de un pedido los calcula el servidor. El primer pedido tiene un **10 % de descuento**.
- Estados de un pedido: `PENDIENTE → PAGADO → ENTREGADO`, o `PENDIENTE → CANCELADO`.
- Un producto con ventas se desactiva en vez de borrarse. No se borra una categoría con productos ni un usuario con pedidos, y siempre queda al menos un administrador.

## Conexión con el frontend

El frontend llama a rutas relativas (`/api/...`) y Vite las reenvía a `http://localhost:8080`. Para usarlos juntos:

```bash
# Terminal 1 (api-milsabores)
./mvnw spring-boot:run

# Terminal 2 (mil-sabores)
npm run dev        # http://localhost:5173
```

## Logs

La consola muestra cada petición y el SQL que generó:

```
INFO  RequestLogFilter : → GET /api/categorias
DEBUG org.hibernate.SQL : select c1_0.id, c1_0.nombre from categoria c1_0 order by c1_0.nombre
INFO  RequestLogFilter : ← 200 GET /api/categorias (73 ms)
```

Se apagan con `LOG_REQUESTS=OFF`, `LOG_SQL=OFF` y `LOG_SQL_PARAMS=OFF`.

## Pruebas

```bash
./mvnw test
```

Son pruebas de integración con MockMvc sobre H2: levantan la aplicación completa, por lo que no necesitan MySQL ni el servidor encendido.

## Estructura

```
src/main/java/cl/duoc/api_milsabores/
├── controller/          Endpoints REST
├── service/             Reglas de negocio y transacciones
├── repository/          Acceso a datos (Spring Data JPA)
├── model/               Entidades JPA (tablas)
├── dto/                 JSON de entrada y salida, con validaciones
├── config/              Seguridad, JWT, CORS, Swagger, logs, datos iniciales
└── common/
    ├── error/           Formato único de errores
    └── validation/      RUN, dominios de correo, regiones y comunas
```

## Problemas comunes

| Síntoma | Causa y solución |
| --- | --- |
| `Port 8080 was already in use` | Ya hay otra instancia corriendo (por ejemplo, desde el IDE). Detenla o usa `PORT=8081` |
| `Communications link failure` al arrancar | MySQL no está encendido: ejecuta `docker compose up -d` o usa el perfil `h2` |
| `JWT_SECRET debe tener al menos 32 caracteres` | Define una clave más larga en `.env` |
| Las sesiones se cierran al reiniciar el servidor | No hay `JWT_SECRET` definido: se genera una clave nueva en cada arranque |
| El frontend dice "No se pudo conectar con el servidor" | El backend no está en el puerto 8080, o el frontend no se inició con `npm run dev` |
| 401 en Swagger | El token venció (15 minutos): repite el login y vuelve a usar **Authorize** |
