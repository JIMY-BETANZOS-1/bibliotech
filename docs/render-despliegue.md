# Despliegue en Render (paso a paso)

Prerrequisito: haber ejecutado cd.yml una vez (publica las imágenes) y hacer públicos los dos paquetes en GitHub
(Perfil → Packages → bibliotech-backend/frontend → Package settings → Change visibility → Public).

1. **PostgreSQL**: New → PostgreSQL (plan Free). Copie *Hostname, Database, Username, Password* (conexión interna).
2. **Backend**: New → Web Service → *Existing image* → `ghcr.io/<usuario>/bibliotech-backend:latest`.
   Variables: `SPRING_PROFILES_ACTIVE=prod`, `DB_URL=jdbc:postgresql://<hostname>:5432/<database>`, `DB_USER`, `DB_PASSWORD`.
   Health Check Path: `/api/libros`. Anote su URL (`https://bibliotech-backend.onrender.com`).
3. **Frontend**: New → Web Service → *Existing image* → `ghcr.io/<usuario>/bibliotech-frontend:latest`.
   Variables: `BACKEND_URL=https://bibliotech-backend.onrender.com`, `PORT=80`. Health Check Path: `/`.
4. **Deploy Hook**: en cada servicio → Settings → Deploy Hook → copiar la URL y guardarla en GitHub (Settings → Secrets and variables → Actions → *Secrets*) como `RENDER_DEPLOY_HOOK_BACKEND` y `RENDER_DEPLOY_HOOK_FRONTEND`.
5. Variable de Actions (*Variables*) `URL_PUBLICA=https://<frontend>.onrender.com` para la verificación automática.
6. Haga un merge a `main`: el CD publica y redespliega. Abra la URL pública (HTTPS lo provee Render).

Notas: el plan gratuito suspende el servicio tras inactividad (primer acceso ~1 min). El frontend llama a `/api` en su mismo dominio y nginx lo reenvía al backend.
