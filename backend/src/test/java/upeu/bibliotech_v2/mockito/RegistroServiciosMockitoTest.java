package upeu.bibliotech_v2.mockito;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import upeu.bibliotech_v2.dto.EstudianteRequest;
import upeu.bibliotech_v2.dto.LibroRequest;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.service.EstudianteService;
import upeu.bibliotech_v2.service.LibroService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** RN-01 y RN-02 en la capa de servicio, con los repositorios simulados. */
@ExtendWith(MockitoExtension.class)
class RegistroServiciosMockitoTest {

    @Mock
    private LibroRepository libroRepository;

    @Mock
    private EstudianteRepository estudianteRepository;

    @InjectMocks
    private LibroService libroService;

    @InjectMocks
    private EstudianteService estudianteService;

    @Test
    @DisplayName("RN-01: registra un libro con ISBN nuevo")
    void registraLibroNuevo() {
        when(libroRepository.existsByIsbn("978-1")).thenReturn(false);
        when(libroRepository.save(any(Libro.class))).thenAnswer(inv -> inv.getArgument(0));

        Libro libro = libroService.registrar(new LibroRequest(" 978-1 ", " Java ", "Gosling", 4));

        assertEquals("978-1", libro.getIsbn());
        assertEquals("Java", libro.getTitulo());
        assertEquals("DISPONIBLE", libro.getEstado());
        verify(libroRepository).save(any(Libro.class));
    }

    @Test
    @DisplayName("RN-01: rechaza un ISBN repetido y no guarda")
    void rechazaIsbnRepetido() {
        when(libroRepository.existsByIsbn("978-1")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> libroService.registrar(new LibroRequest("978-1", "Java", "Gosling", 4)));

        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    @DisplayName("RN-01: lista los libros y busca por id")
    void listaYBuscaLibros() {
        Libro libro = new Libro("978-1", "Java", "Gosling", 4);
        when(libroRepository.findAll()).thenReturn(List.of(libro));
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.findById(2L)).thenReturn(Optional.empty());

        assertEquals(1, libroService.listar().size());
        assertSame(libro, libroService.buscarPorId(1L));
        assertThrows(RecursoNoEncontradoException.class, () -> libroService.buscarPorId(2L));
    }

    @Test
    @DisplayName("RN-02: el estudiante nuevo queda ACTIVO")
    void estudianteNuevoQuedaActivo() {
        when(estudianteRepository.existsByDni("70000001")).thenReturn(false);
        when(estudianteRepository.save(any(Estudiante.class))).thenAnswer(inv -> inv.getArgument(0));

        Estudiante estudiante = estudianteService.registrar(new EstudianteRequest("Juan Perez", "70000001"));

        assertEquals("ACTIVO", estudiante.getEstado());
        assertEquals("70000001", estudiante.getDni());
    }

    @Test
    @DisplayName("RN-02: rechaza un DNI repetido y no guarda")
    void rechazaDniRepetido() {
        when(estudianteRepository.existsByDni("70000001")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> estudianteService.registrar(new EstudianteRequest("Juan Perez", "70000001")));

        verify(estudianteRepository, never()).save(any(Estudiante.class));
    }
}
