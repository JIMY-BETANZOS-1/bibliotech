# SonarCloud
1. sonarcloud.io → entrar con GitHub → *Analyze new project* → seleccionar el repositorio.
2. Administration → Analysis Method → **desactivar Automatic Analysis** (se analiza desde CI).
3. My Account → Security → generar token → GitHub Secret `SONAR_TOKEN`.
4. Variables de Actions: `SONAR_PROJECT_KEY` (ej. `usuario_bibliotech`) y `SONAR_ORGANIZATION`.
5. El paso falla el pipeline si el *quality gate* no se aprueba (`sonar.qualitygate.wait=true`).
