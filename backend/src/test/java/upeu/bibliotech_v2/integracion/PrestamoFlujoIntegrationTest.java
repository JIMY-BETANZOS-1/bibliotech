package upeu.bibliotech_v2.integracion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import upeu.bibliotech_v2.dto.EstudianteRequest;
import upeu.bibliotech_v2.dto.LibroRequest;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;
import upeu.bibliotech_v2.service.EstudianteService;
import upeu.bibliotech_v2.service.LibroService;
import upeu.bibliotech_v2.service.PrestamoService;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @SpringBootTest del flujo completo contra una base H2 en memoria con datos controlados:
 * registrar préstamo baja un ejemplar; sin ejemplares se rechaza; devolver lo restituye.
 */
@SpringBootTest
class PrestamoFlujoIntegrationTest {

    @Autowired
    private PrestamoService prestamoService;
    @Autowired
    private LibroService libroService;
    @Autowired
    private EstudianteService estudianteService;
    @Autowired
    private LibroRepository libroRepository;
    @Autowired
    private EstudianteRepository estudianteRepository;
    @Autowired
    private PrestamoRepository prestamoRepository;

    @BeforeEach
    void limpiarDatos() {
        prestamoRepository.deleteAll();
        estudianteRepository.deleteAll();
        libroRepository.deleteAll();
    }

    private Libro crearLibro(String isbn, int ejemplares) {
        return libroService.registrar(new LibroRequest(isbn, "Libro " + isbn, "Autor", ejemplares));
    }

    private Estudiante crearEstudiante(String dni) {
        return estudianteService.registrar(new EstudianteRequest("Estudiante " + dni, dni));
    }

    @Test
    @DisplayName("Registrar un préstamo baja un ejemplar y el préstamo queda ACTIVO")
    void registrarBajaUnEjemplar() {
        Libro libro = crearLibro("A-1", 2);
        Estudiante estudiante = crearEstudiante("10000001");

        Prestamo prestamo = prestamoService.registrarPrestamo(estudiante.getId(), libro.getId());

        assertEquals("ACTIVO", prestamo.getEstado());
        Libro actualizado = libroRepository.findById(libro.getId()).orElseThrow();
        assertEquals(1, actualizado.getEjemplaresDisponibles());
        assertEquals("DISPONIBLE", actualizado.getEstado());
    }

    @Test
    @DisplayName("Sin ejemplares el préstamo se rechaza y no se crea nada")
    void sinEjemplaresSeRechaza() {
        Libro libro = crearLibro("A-2", 0);
        Estudiante estudiante = crearEstudiante("10000002");

        assertThrows(ReglaNegocioException.class,
                () -> prestamoService.registrarPrestamo(estudiante.getId(), libro.getId()));

        assertEquals(0, prestamoRepository.count());
        assertEquals(0, libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Devolver el libro lo restituye y el préstamo pasa a DEVUELTO")
    void devolverRestituyeElEjemplar() {
        Libro libro = crearLibro("A-3", 1);
        Estudiante estudiante = crearEstudiante("10000003");
        Prestamo prestamo = prestamoService.registrarPrestamo(estudiante.getId(), libro.getId());
        assertEquals(0, libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles());

        Prestamo devuelto = prestamoService.devolverLibro(prestamo.getId());

        assertEquals("DEVUELTO", devuelto.getEstado());
        Libro actualizado = libroRepository.findById(libro.getId()).orElseThrow();
        assertEquals(1, actualizado.getEjemplaresDisponibles());
        assertThrows(ReglaNegocioException.class, () -> prestamoService.devolverLibro(prestamo.getId()));
    }

    @Test
    @DisplayName("El cuarto préstamo activo de un estudiante se rechaza")
    void cuartoPrestamoSeRechaza() {
        Libro libro = crearLibro("A-4", 10);
        Estudiante estudiante = crearEstudiante("10000004");
        for (int i = 0; i < 3; i++) {
            prestamoService.registrarPrestamo(estudiante.getId(), libro.getId());
        }

        assertThrows(ReglaNegocioException.class,
                () -> prestamoService.registrarPrestamo(estudiante.getId(), libro.getId()));

        assertEquals(3, prestamoRepository.count());
        assertEquals(7, libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("ISBN y DNI repetidos se rechazan; un préstamo inexistente da 404")
    void unicidadYNoEncontrado() {
        crearLibro("A-5", 1);
        crearEstudiante("10000005");

        assertThrows(ReglaNegocioException.class, () -> crearLibro("A-5", 3));
        assertThrows(ReglaNegocioException.class, () -> crearEstudiante("10000005"));
        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.devolverLibro(9999L));
    }

    @Test
    @DisplayName("El contexto de Spring carga y el estudiante nuevo queda ACTIVO")
    void contextoCargaYEstudianteActivo() {
        Estudiante estudiante = crearEstudiante("10000006");

        assertNotNull(estudiante.getId());
        assertEquals("ACTIVO", estudiante.getEstado());
    }
}
