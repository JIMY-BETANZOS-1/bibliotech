# DOCKER.md · BiblioTech contenerizado

Documentación técnica del despliegue local de BiblioTech con Docker y Docker Compose.
Curso: Pruebas y Despliegue de Software · Sesión 9 · Universidad Peruana Unión.
Estudiante: Chatta Betanzos, Jimy Alexander (C7-GU).

Repositorio: **<https://github.com/TU-USUARIO/TU-REPOSITORIO>** <!-- reemplazar por el enlace real -->

## 1. Requisitos previos

| Requisito | Versión usada |
|---|---|
| Docker Desktop (motor) | 29.4.1 |
| Docker Compose | v5.1.3 |
| Puertos libres | 4200 (frontend) y 8080 (backend) |

No hace falta instalar Java, Node.js ni PostgreSQL: todo viene dentro de las imágenes.

## 2. Estructura de contenedores

```
bibliotech/
├── Dockerfile              ← backend (Spring Boot, multi-stage)
├── .dockerignore
├── pom.xml · src/          ← código del backend
├── frontend/
│   ├── Dockerfile          ← frontend (Angular + Nginx, multi-stage)
│   ├── nginx.conf
│   ├── .dockerignore
│   └── package.json · angular.json · src/
├── docker-compose.yml
├── .env.example            ← plantilla de credenciales (se sube a GitHub)
└── .env                    ← credenciales reales (NO se sube a GitHub)
```

```
 Navegador ──► localhost:4200 ──► [ frontend: Nginx + Angular, puerto 80 ]
                                         │  /api/  (proxy_pass)
                                         ▼
                                  [ backend: Spring Boot, puerto 8080 ]
                                         │  jdbc:postgresql://db:5432/bibliotech_db
                                         ▼
                                  [ db: PostgreSQL 17, puerto 5432 ]
                                         └── volumen postgres_data
```

| Servicio | Imagen / build | Función | Puerto publicado |
|---|---|---|---|
| `db` | `postgres:17` | Base de datos; sus datos persisten en el volumen `postgres_data` | ninguno (solo red interna) |
| `backend` | `Dockerfile` de la raíz | API REST de préstamos (regla del estudiante suspendido, límite de 3 préstamos, ejemplares) | 8080 |
| `frontend` | `frontend/Dockerfile` | Interfaz Angular servida por Nginx; reenvía `/api/` al backend | 4200 → 80 |

Los dos Dockerfiles son **multi-stage**: una etapa compila (JDK + Maven, o Node) y otra solo ejecuta (JRE, o Nginx), de modo que la imagen final es ligera.

**Perfiles de Spring.** Sin variables de entorno, el backend usa repositorios en memoria (así corren las pruebas JUnit y el CI de GitHub Actions). Con `SPRING_PROFILES_ACTIVE=postgres`, que es lo que define `docker-compose.yml`, usa PostgreSQL mediante JPA. `localhost` dentro del contenedor `backend` es el propio backend, por eso la URL de conexión usa `db`, el nombre del servicio.

## 3. Comandos

Primera vez: copiar la plantilla de credenciales (en CMD: `copy .env.example .env`).

| Comando | Función |
|---|---|
| `docker --version` · `docker compose version` | Verificar la instalación |
| `docker compose config` | Validar el YAML y ver las variables ya sustituidas |
| `docker compose up -d --build` | Construir las imágenes y levantar los tres servicios en segundo plano |
| `docker compose ps` | Ver el estado de los servicios (`db` debe estar *healthy*) |
| `docker compose logs -f backend` | Seguir los registros del backend |
| `docker images` | Listar las imágenes construidas |
| `docker ps -a` | Listar todos los contenedores |
| `docker compose stop` / `docker compose start` | Detener / volver a iniciar sin borrar nada |
| `docker compose down` | Detener y eliminar contenedores y red (los datos se conservan) |
| `docker compose down -v` | Además borra el volumen: **elimina la base de datos** |

Verificación de la API desde el anfitrión:

```
curl http://localhost:8080/api/books
curl -X POST http://localhost:8080/api/loans -H "Content-Type: application/json" -d "{\"studentId\":2,\"bookId\":1}"
```

El segundo comando debe responder `409` con el mensaje «El estudiante está suspendido y no puede solicitar préstamos».

## 4. Capturas del sistema funcionando

**Los tres servicios en ejecución** (`db` aparece *healthy*):

![docker compose ps](docs/capturas/compose-ps.png)

**Frontend en el navegador** (`http://localhost:4200`):

![Frontend en el navegador](docs/capturas/frontend.png)

**Regla del estudiante suspendido:** el backend responde 409 y el frontend muestra el mensaje:

![Préstamo rechazado a estudiante suspendido](docs/capturas/suspendido.png)

**Préstamo válido:** se registra el préstamo #1 y el catálogo descuenta el ejemplar:

![Préstamo registrado](docs/capturas/prestamo-ok.png)

**Persistencia:** tras `docker compose down` y `docker compose up -d` el préstamo sigue ahí, porque los datos viven en el volumen `postgres_data`:

![Persistencia tras down y up](docs/capturas/persistencia.png)

**Logs del backend** sin errores de conexión: perfil `postgres`, `HikariPool-1 - Added connection` y `Started BiblioTechApplication`:

![Logs del backend](docs/capturas/logs-backend.png)

## 5. Problemas encontrados y cómo se resolvieron

| Problema | Causa | Solución |
|---|---|---|
| El repositorio de la Sesión 8 solo tenía el backend: sin frontend, sin base de datos y sin `mvnw` | La práctica de CI solo necesitaba el backend con pruebas en memoria | Se agregó el frontend Angular (`frontend/`), persistencia JPA + PostgreSQL con el perfil `postgres` (los repositorios en memoria y las pruebas siguen igual) y se usó la imagen `maven:3.9-eclipse-temurin-21` en la etapa de compilación en vez del Maven Wrapper |
| Con PostgreSQL el ejemplar descontado no se guardaba | En memoria el objeto es compartido; con una base de datos hay que guardarlo | `LoanService` llama a `books.save(book)` y el método es `@Transactional` |
