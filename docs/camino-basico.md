# Prueba de camino básico

## registrarPrestamo(estudianteId, libroId)
Nodos: 1 buscar libro · D1 ¿libro existe? · D2 ¿ejemplares > 0? · 3 buscar estudiante · D3 ¿estudiante ACTIVO? · D4 ¿activos < 3? · 5 descontar ejemplar y guardar préstamo · F fin.

```mermaid
flowchart TD
  I([Inicio]) --> D1{D1 libro existe}
  D1 -- no --> E1[404 libro no existe]
  D1 -- si --> D2{D2 ejemplares > 0}
  D2 -- no --> E2[409 sin ejemplares]
  D2 -- si --> D3{D3 estudiante ACTIVO}
  D3 -- no --> E3[409 estudiante inactivo]
  D3 -- si --> D4{D4 activos < 3}
  D4 -- no --> E4[409 limite de 3]
  D4 -- si --> OK[ejemplares-1 y guardar prestamo ACTIVO]
```
V(G) = decisiones + 1 = 4 + 1 = **5** (también aristas − nodos + 2).

| Camino | Ruta | Caso de prueba (JUnit) | Resultado esperado |
|---|---|---|---|
| CB-R1 | D1 no | libro inexistente | RecursoNoEncontradoException |
| CB-R2 | D1 sí, D2 no | ejemplares = 0 | ReglaNegocioException |
| CB-R3 | D1, D2 sí, D3 no | estudiante INACTIVO | ReglaNegocioException |
| CB-R4 | …D3 sí, D4 no | 3 préstamos activos | ReglaNegocioException |
| CB-R5 | todo sí | caso feliz | préstamo ACTIVO, ejemplares − 1 |
| CB-R6 | (extra) estudiante inexistente | `orElseThrow` | RecursoNoEncontradoException |

## devolverLibro(prestamoId)
```mermaid
flowchart TD
  I([Inicio]) --> D1{D1 prestamo existe}
  D1 -- no --> E1[404]
  D1 -- si --> D2{D2 estado ACTIVO}
  D2 -- no --> E2[409 ya devuelto]
  D2 -- si --> OK[ejemplares+1 y estado DEVUELTO]
```
V(G) = 2 + 1 = **3**. Casos: CB-D1 inexistente, CB-D2 ya devuelto, CB-D3 devolución correcta.
Clases: `unitarias/CaminoBasicoRegistrarPrestamoTest`, `unitarias/CaminoBasicoDevolverLibroTest`.
