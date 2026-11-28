package upeu.bibliotech_v2.mockito;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * PrestamoService con repositorios simulados (@Mock y @InjectMocks): un caso exitoso con verify(save)
 * y casos de rechazo con verify(never()). No toca la base de datos.
 */
@ExtendWith(MockitoExtension.class)
class PrestamoServiceMockitoTest {

    @Mock
    private EstudianteRepository estudianteRepository;

    @Mock
    private LibroRepository libroRepository;

    @Mock
    private PrestamoRepository prestamoRepository;

    @InjectMocks
    private PrestamoService prestamoService;

    @Test
    @DisplayName("Registrar préstamo exitoso: guarda el libro con un ejemplar menos y guarda el préstamo ACTIVO")
    void registrarPrestamoExitoso() {
        // Arrange
        Libro libro = new Libro("978-1", "Java", "Gosling", 3);
        Estudiante estudiante = new Estudiante("Juan", "70000001", "ACTIVO");
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, "ACTIVO")).thenReturn(0L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Prestamo prestamo = prestamoService.registrarPrestamo(1L, 1L);

        // Assert
        ArgumentCaptor<Libro> libroGuardado = ArgumentCaptor.forClass(Libro.class);
        verify(libroRepository).save(libroGuardado.capture());
        assertEquals(2, libroGuardado.getValue().getEjemplaresDisponibles());
        verify(prestamoRepository, times(1)).save(any(Prestamo.class));
        assertEquals("ACTIVO", prestamo.getEstado());
    }

    @Test
    @DisplayName("Sin ejemplares: rechaza y no guarda nada")
    void rechazaSinEjemplares() {
        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(new Libro("978-1", "Java", "Gosling", 0)));

        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 1L));

        verify(libroRepository, never()).save(any(Libro.class));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }

    @Test
    @DisplayName("Estudiante INACTIVO: rechaza y no guarda nada")
    void rechazaEstudianteInactivo() {
        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(new Libro("978-1", "Java", "Gosling", 3)));
        when(estudianteRepository.findById(3L))
                .thenReturn(Optional.of(new Estudiante("Carlos", "70000003", "INACTIVO")));

        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(3L, 1L));

        verify(libroRepository, never()).save(any(Libro.class));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }

    @Test
    @DisplayName("Tercer préstamo activo ya alcanzado: rechaza y no guarda nada")
    void rechazaPorLimiteDePrestamos() {
        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(new Libro("978-1", "Java", "Gosling", 3)));
        when(estudianteRepository.findById(1L))
                .thenReturn(Optional.of(new Estudiante("Juan", "70000001", "ACTIVO")));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, "ACTIVO")).thenReturn(3L);

        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 1L));

        verify(libroRepository, never()).save(any(Libro.class));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }

    @Test
    @DisplayName("Devolver libro: sube un ejemplar y marca el préstamo como DEVUELTO")
    void devolverLibroExitoso() {
        Libro libro = new Libro("978-1", "Java", "Gosling", 0);
        Prestamo prestamo = new Prestamo(
                new Estudiante("Juan", "70000001", "ACTIVO"), libro, LocalDate.of(2026, 11, 20), "ACTIVO");
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        Prestamo resultado = prestamoService.devolverLibro(5L);

        verify(libroRepository).save(libro);
        assertEquals(1, libro.getEjemplaresDisponibles());
        assertEquals("DEVUELTO", resultado.getEstado());
    }

    @Test
    @DisplayName("Devolver un préstamo ya devuelto: rechaza y no guarda nada")
    void devolverPrestamoYaDevueltoNoGuarda() {
        Prestamo prestamo = new Prestamo(
                new Estudiante("Juan", "70000001", "ACTIVO"),
                new Libro("978-1", "Java", "Gosling", 1), LocalDate.of(2026, 11, 20), "DEVUELTO");
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));

        assertThrows(ReglaNegocioException.class, () -> prestamoService.devolverLibro(5L));

        verify(libroRepository, never()).save(any(Libro.class));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }
}
