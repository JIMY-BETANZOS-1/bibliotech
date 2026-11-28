# Pruebas de rendimiento (JMeter)

Plan: `bibliotech.jmx`. Preparación crea un libro con 1 000 000 ejemplares; cada usuario virtual crea un estudiante,
consulta `GET /api/libros` y registra `POST /api/prestamos`.

## Ejecución (sin interfaz)
```
jmeter -n -t performance/bibliotech.jmx -Jhost=localhost -Jport=8080 -Jprotocol=http -Jthreads=50 -Jrampup=20 -Jloops=5 -l performance/resultados.jtl -e -o performance/reporte
```
Contra Render: `-Jhost=<backend>.onrender.com -Jport=443 -Jprotocol=https` (despierte antes el servicio; el plan gratuito se suspende).

Parámetros: `threads` usuarios concurrentes, `rampup` segundos de subida, `loops` iteraciones.
Métricas a reportar (reporte HTML → Statistics): tiempo promedio, percentil 90/95, rendimiento (req/s) y % de error.
