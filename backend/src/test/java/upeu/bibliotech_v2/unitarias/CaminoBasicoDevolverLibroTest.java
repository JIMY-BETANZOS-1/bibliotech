package upeu.bibliotech_v2.unitarias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;
import upeu.bibliotech_v2.service.PrestamoService;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Camino básico de devolverLibro() (RN-04).
 * Decisiones: D1 el préstamo existe, D2 el préstamo está ACTIVO. V(G) = 2 + 1 = 3 caminos independientes.
 */
class CaminoBasicoDevolverLibroTest {

    private PrestamoRepository prestamoRepository;
    private LibroRepository libroRepository;
    private PrestamoService servicio;

    @BeforeEach
    void preparar() {
        prestamoRepository = mock(PrestamoRepository.class);
        libroRepository = mock(LibroRepository.class);
        servicio = new PrestamoService(mock(EstudianteRepository.class), libroRepository, prestamoRepository);
    }

    private Prestamo prestamo(Libro libro, String estado) {
        Estudiante estudiante = new Estudiante("Juan", "70000001", "ACTIVO");
        return new Prestamo(estudiante, libro, LocalDate.of(2026, 11, 20), estado);
    }

    @Test
    @DisplayName("CB-D1 · D1 verdadero: el préstamo no existe → 404")
    void camino1PrestamoNoExiste() {
        when(prestamoRepository.findById(50L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException error = assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.devolverLibro(50L));

        assertEquals("El préstamo no existe", error.getMessage());
    }

    @Test
    @DisplayName("CB-D2 · D2 verdadero: el préstamo ya está DEVUELTO → rechazo")
    void camino2PrestamoYaDevuelto() {
        Prestamo devuelto = prestamo(new Libro("978-1", "Java", "Gosling", 2), "DEVUELTO");
        when(prestamoRepository.findById(1L)).thenReturn(Optional.of(devuelto));

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.devolverLibro(1L));

        assertEquals("El préstamo ya fue devuelto", error.getMessage());
    }

    @Test
    @DisplayName("CB-D3 · Préstamo ACTIVO → pasa a DEVUELTO y sube un ejemplar")
    void camino3DevolucionExitosa() {
        Libro libro = new Libro("978-1", "Java", "Gosling", 1);
        Prestamo activo = prestamo(libro, "ACTIVO");
        when(prestamoRepository.findById(1L)).thenReturn(Optional.of(activo));
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        Prestamo resultado = servicio.devolverLibro(1L);

        assertEquals("DEVUELTO", resultado.getEstado());
        assertEquals(2, libro.getEjemplaresDisponibles());
    }
}
