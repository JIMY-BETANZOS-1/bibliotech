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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Camino básico de registrarPrestamo() (RN-03).
 * Decisiones: D1 libro existe, D2 ejemplares > 0, D3 estudiante ACTIVO, D4 menos de 3 préstamos activos.
 * V(G) = 4 + 1 = 5 caminos independientes. Un caso por camino (CB-R1 a CB-R5) más el caso del estudiante inexistente.
 */
class CaminoBasicoRegistrarPrestamoTest {

    private EstudianteRepository estudianteRepository;
    private LibroRepository libroRepository;
    private PrestamoRepository prestamoRepository;
    private PrestamoService servicio;

    @BeforeEach
    void preparar() {
        estudianteRepository = mock(EstudianteRepository.class);
        libroRepository = mock(LibroRepository.class);
        prestamoRepository = mock(PrestamoRepository.class);
        servicio = new PrestamoService(estudianteRepository, libroRepository, prestamoRepository);
    }

    @Test
    @DisplayName("CB-R1 · D1 verdadero: el libro no existe → 404")
    void camino1LibroNoExiste() {
        when(libroRepository.findById(99L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException error = assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.registrarPrestamo(1L, 99L));

        assertEquals("El libro no existe", error.getMessage());
    }

    @Test
    @DisplayName("CB-R2 · D1 falso, D2 verdadero: el libro no tiene ejemplares → rechazo")
    void camino2SinEjemplares() {
        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(new Libro("978-1", "Java", "Gosling", 0)));

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarPrestamo(1L, 1L));

        assertEquals("No hay ejemplares disponibles", error.getMessage());
    }

    @Test
    @DisplayName("CB-R3 · D3 verdadero: el estudiante no está ACTIVO → rechazo")
    void camino3EstudianteInactivo() {
        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(new Libro("978-1", "Java", "Gosling", 2)));
        when(estudianteRepository.findById(3L))
                .thenReturn(Optional.of(new Estudiante("Carlos", "70000003", "INACTIVO")));

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarPrestamo(3L, 1L));

        assertEquals("El estudiante no está activo", error.getMessage());
    }

    @Test
    @DisplayName("CB-R4 · D4 verdadero: ya tiene 3 préstamos activos → rechazo")
    void camino4LimiteDePrestamos() {
        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(new Libro("978-1", "Java", "Gosling", 2)));
        when(estudianteRepository.findById(1L))
                .thenReturn(Optional.of(new Estudiante("Juan", "70000001", "ACTIVO")));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, "ACTIVO")).thenReturn(3L);

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarPrestamo(1L, 1L));

        assertEquals("El estudiante ya tiene 3 préstamos activos", error.getMessage());
    }

    @Test
    @DisplayName("CB-R5 · Todas las decisiones superadas → préstamo ACTIVO y baja un ejemplar")
    void camino5PrestamoExitoso() {
        Libro libro = new Libro("978-1", "Java", "Gosling", 2);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L))
                .thenReturn(Optional.of(new Estudiante("Juan", "70000001", "ACTIVO")));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, "ACTIVO")).thenReturn(2L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        Prestamo prestamo = servicio.registrarPrestamo(1L, 1L);

        assertEquals("ACTIVO", prestamo.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
        assertNotNull(prestamo.getFechaPrestamo());
    }

    @Test
    @DisplayName("CB-R6 · El estudiante no existe (orElseThrow) → 404")
    void estudianteNoExiste() {
        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(new Libro("978-1", "Java", "Gosling", 2)));
        when(estudianteRepository.findById(77L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException error = assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.registrarPrestamo(77L, 1L));

        assertEquals("El estudiante no existe", error.getMessage());
    }
}
