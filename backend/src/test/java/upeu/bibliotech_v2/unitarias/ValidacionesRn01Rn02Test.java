package upeu.bibliotech_v2.unitarias;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import upeu.bibliotech_v2.dto.EstudianteRequest;
import upeu.bibliotech_v2.dto.LibroRequest;
import upeu.bibliotech_v2.model.Libro;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias (JUnit 5, patrón AAA) de las validaciones de RN-01 (libro) y RN-02 (estudiante).
 * Cada caso CP-xx sale de la tabla de casos de prueba de la Sesión 1.
 */
class ValidacionesRn01Rn02Test {

    private static ValidatorFactory fabrica;
    private static Validator validador;

    @BeforeAll
    static void iniciar() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void cerrar() {
        fabrica.close();
    }

    private List<String> mensajes(Object objeto) {
        return validador.validate(objeto).stream()
                .map(violacion -> violacion.getMessage())
                .toList();
    }

    @Test
    @DisplayName("CP01 · Libro con todos los datos correctos no tiene errores")
    void libroValidoNoTieneErrores() {
        // Arrange
        LibroRequest libro = new LibroRequest("978-0134685991", "Java", "Gosling", 5);
        // Act
        List<String> errores = mensajes(libro);
        // Assert
        assertTrue(errores.isEmpty());
    }

    @Test
    @DisplayName("CP02 · ISBN vacío se rechaza")
    void isbnVacioSeRechaza() {
        LibroRequest libro = new LibroRequest("  ", "Java", "Gosling", 5);

        List<String> errores = mensajes(libro);

        assertEquals(List.of("El ISBN es obligatorio"), errores);
    }

    @Test
    @DisplayName("CP03 · Título vacío se rechaza")
    void tituloVacioSeRechaza() {
        LibroRequest libro = new LibroRequest("978-0134685991", "", "Gosling", 5);

        List<String> errores = mensajes(libro);

        assertEquals(List.of("El título es obligatorio"), errores);
    }

    @Test
    @DisplayName("CP04 · Autor nulo se rechaza")
    void autorNuloSeRechaza() {
        LibroRequest libro = new LibroRequest("978-0134685991", "Java", null, 5);

        List<String> errores = mensajes(libro);

        assertEquals(List.of("El autor es obligatorio"), errores);
    }

    @Test
    @DisplayName("CP05 · Ejemplares negativos (-1) se rechazan")
    void ejemplaresNegativosSeRechazan() {
        LibroRequest libro = new LibroRequest("978-0134685991", "Java", "Gosling", -1);

        List<String> errores = mensajes(libro);

        assertEquals(List.of("Los ejemplares no pueden ser negativos"), errores);
    }

    @Test
    @DisplayName("CP06 · Ejemplares = 0 (borde) es válido y el libro queda NO DISPONIBLE")
    void ejemplaresCeroEsValidoYNoDisponible() {
        LibroRequest solicitud = new LibroRequest("978-0134685991", "Java", "Gosling", 0);
        Libro libro = new Libro(solicitud.isbn(), solicitud.titulo(), solicitud.autor(),
                solicitud.ejemplaresDisponibles());

        List<String> errores = mensajes(solicitud);

        assertTrue(errores.isEmpty());
        assertEquals("NO DISPONIBLE", libro.getEstado());
    }

    @Test
    @DisplayName("CP07 · Con ejemplares > 0 el estado calculado es DISPONIBLE")
    void conEjemplaresElEstadoEsDisponible() {
        Libro libro = new Libro("978-0134685991", "Java", "Gosling", 1);

        String estado = libro.getEstado();

        assertEquals("DISPONIBLE", estado);
    }

    @Test
    @DisplayName("CP08 · Estudiante sin DNI se rechaza")
    void estudianteSinDniSeRechaza() {
        EstudianteRequest estudiante = new EstudianteRequest("Juan Perez", "");

        List<String> errores = mensajes(estudiante);

        assertEquals(List.of("El DNI es obligatorio"), errores);
    }

    @Test
    @DisplayName("CP09 · Estudiante sin nombre se rechaza")
    void estudianteSinNombreSeRechaza() {
        EstudianteRequest estudiante = new EstudianteRequest(null, "70000001");

        List<String> errores = mensajes(estudiante);

        assertEquals(List.of("El nombre es obligatorio"), errores);
    }

    @Test
    @DisplayName("CP10 · Estudiante con nombre y DNI es válido")
    void estudianteValidoNoTieneErrores() {
        EstudianteRequest estudiante = new EstudianteRequest("Juan Perez", "70000001");

        List<String> errores = mensajes(estudiante);

        assertTrue(errores.isEmpty());
    }
}
