# BiblioTech — Pruebas y Despliegue del Software (UPEU · C7-GU)

Sistema de biblioteca (Spring Boot 4 / Java 21 + Angular 22 + PostgreSQL) con estrategia de pruebas (Producto U1) y pipeline CI/CD con contenedores (Producto U2).

- Estudiante: Chatta Betanzos, Jimy Alexander
- Docente: M.C. Ing. Dayvis Víctor Farfan Gavancho
- Repositorio: <COMPLETAR_URL_DEL_REPOSITORIO>
- URL pública (Render): <COMPLETAR_URL_FRONTEND>

## Estructura
```
backend/    Spring Boot (src/test: unitarias, mockito, integracion)
frontend/   Angular (src/app/libros, src/app/prestamos)
e2e/        Cypress (3 flujos)
postman/    coleccion.json + entorno.json (Newman)
performance/ bibliotech.jmx (JMeter)
docs/       estrategia de pruebas, camino básico, ramas, entrega, Render
.github/    workflows ci, cd, seguridad + dependabot
```

## Comandos de verificación
| Qué | Comando |
|---|---|
| Pruebas backend | `cd backend; mvn test` |
| Backend + JaCoCo ≥ 80 % | `cd backend; mvn verify` (reporte: `backend/target/site/jacoco/index.html`) |
| Pruebas Angular | `cd frontend; npm ci; ng test --watch=false --coverage` |
| Cypress | `docker compose up -d --build` y luego `cd e2e; npm ci; npx cypress run` |
| Newman | `newman run postman/coleccion.json -e postman/entorno.json` |
| JMeter | ver `performance/README.md` |
| Contenedores | `copy .env.example .env` (complete la contraseña) → `docker compose up -d --build` → `docker compose ps` |
| Imagen publicada | `docker pull ghcr.io/<usuario>/bibliotech-backend:1.0.0` |

> Nota: en Angular 22 (runner Vitest) el indicador es `--coverage`; `--code-coverage` ya no existe.

## Perfiles y secretos
- `dev` (por defecto): datos de demostración, SQL visible. `prod`: sin datos de prueba, sin trazas en errores.
- Ninguna credencial está en el código: `.env` (ignorado por Git) en local; GitHub Secrets y variables de Render en producción.

Documentación: `docs/`.
