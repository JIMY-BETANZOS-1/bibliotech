# Estrategia de entrega y versionado

**Estrategia elegida: rolling update (actualización continua) con retroceso por versión.**
Render reemplaza la instancia anterior por la nueva solo cuando la nueva responde al *health check* (`/api/libros` en el backend, `/` en el frontend); si falla, mantiene la anterior.

| Estrategia | Descripción | Decisión |
|---|---|---|
| Rolling | Se reemplazan instancias gradualmente | **Usada** (una instancia, sin costo extra) |
| Blue-green | Dos entornos completos y se conmuta tráfico | Descartada: doble costo en el plan gratuito |
| Canary | Un porcentaje pequeño de tráfico a la nueva versión | Descartada: requiere balanceador y métricas |

## Versionado
Etiquetas semánticas (`v1.0.0`). Cada imagen se publica como `ghcr.io/<usuario>/bibliotech-{backend|frontend}:<versión>` y `:latest`;
los despliegues desde `main` usan `main-<sha7>` para identificar el commit exacto.

## Rollback
1. Identificar la última versión estable (p. ej. `1.0.0`) en *Packages* del repositorio.
2. Re-ejecutar el despliegue con esa imagen: en Render → servicio → *Manual Deploy → Deploy an existing image* (`ghcr.io/<usuario>/bibliotech-backend:1.0.0`), o con el hook:
   `curl -X POST "<HOOK>&imgURL=ghcr.io%2F<usuario>%2Fbibliotech-backend%3A1.0.0"`.
3. Verificar `GET /api/libros` y la URL pública.
Tiempo estimado: menos de 5 minutos. La base de datos solo cambia por `ddl-auto=update` (cambios aditivos), por lo que no requiere restaurar datos.

## Secretos
Solo en GitHub Secrets (`RENDER_DEPLOY_HOOK_BACKEND`, `RENDER_DEPLOY_HOOK_FRONTEND`, `SONAR_TOKEN`, `NVD_API_KEY`) y en variables de entorno de Render (`DB_URL`, `DB_USER`, `DB_PASSWORD`). El registro GHCR usa `GITHUB_TOKEN`.
