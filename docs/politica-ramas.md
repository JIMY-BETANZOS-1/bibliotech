# Política de ramas (Git Flow simplificado)

- `main`: producción. Protegida: solo se integra por Pull Request, con CI en verde. Cada merge dispara el despliegue (cd.yml).
- `develop`: integración. Los `feature/*` se fusionan aquí por Pull Request.
- `feature/<tema>`: una rama por cambio (ej. `feature/pruebas-unitarias`, `feature/pipeline-ci`, `feature/docker`).
- Etiquetas de versión semántica `vMAYOR.MENOR.PARCHE` sobre `main` (v1.0.0).

## Protección de main (Settings → Branches → Add rule)
Require a pull request before merging · Require status checks (Backend, Frontend) · Do not allow bypassing.

## Revisión de Pull Requests (proyecto individual)
El proyecto lo desarrolla una sola persona, por lo que no existe un segundo revisor dentro del equipo.
Se aplica una **autorrevisión documentada**: cada PR incluye la lista de verificación de abajo marcada y se revisa
la pestaña *Files changed* antes de fusionar. Si el docente lo permite, se invita a un compañero como revisor externo.

Lista: ☐ CI en verde ☐ Pruebas nuevas o actualizadas ☐ Sin secretos en el diff ☐ Cobertura ≥ 80 % ☐ Descripción clara.

PR sugeridos (≥3): 1) feature/pruebas-unitarias → develop; 2) feature/pipeline-ci → develop; 3) develop → main (despliegue).
