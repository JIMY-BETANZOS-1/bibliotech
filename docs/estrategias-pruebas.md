# Estrategia integral de pruebas — BiblioTech

## Pirámide de pruebas
| Nivel | Herramienta | Qué valida | Ubicación | Mínimo exigido |
|---|---|---|---|---|
| Unitarias | JUnit 5 (AAA) | CP01–CP10 de RN-01/RN-02 | `backend/src/test/.../unitarias` | 5 |
| Camino básico | JUnit 5 | registrarPrestamo (5+1) y devolverLibro (3) | `unitarias/CaminoBasico*` | 2 |
| Unitarias con dobles | Mockito | servicios aislados de repositorios | `.../mockito` | 4 |
| Integración API | @WebMvcTest | 200, 201, 400, 404, 409 | `.../integracion` | 2 |
| Integración completa | @SpringBootTest + H2 | servicios + JPA reales | `.../integracion` | 2 |
| Frontend | Angular (Vitest) | componentes y servicios | `frontend/src/app` | 4 |
| E2E | Cypress | 3 flujos de usuario | `e2e/` | 3 |
| API | Postman / Newman | 11 solicitudes con pruebas | `postman/` | 8 |
| Rendimiento | JMeter | carga concurrente | `performance/` | — |
| Seguridad | OWASP Dependency-Check, informe OWASP | dependencias | `seguridad.yml` | — |

## Reglas de negocio cubiertas
RN-01 libro (ISBN único y obligatorio, ejemplares ≥ 0) · RN-02 estudiante (DNI único, ACTIVO inicial) ·
RN-03 préstamo (D1 libro existe, D2 ejemplares > 0, D3 estudiante ACTIVO, D4 < 3 activos) · RN-04 devolución.

## Cobertura
JaCoCo exige ≥ 80 % de instrucciones en `mvn verify` (la build falla si no se cumple). Reporte: `backend/target/site/jacoco/index.html`.

## Datos de prueba
Las pruebas de backend usan H2 en memoria (`src/test/resources/application.properties`); no requieren PostgreSQL.
Cypress y Newman generan ISBN/DNI únicos para ser repetibles.
