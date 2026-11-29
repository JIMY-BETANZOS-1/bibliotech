package upeu.bibliotech_v2.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import upeu.bibliotech_v2.controller.EstudianteController;
import upeu.bibliotech_v2.controller.PrestamoController;
import upeu.bibliotech_v2.dto.EstudianteRequest;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.service.EstudianteService;
import upeu.bibliotech_v2.service.PrestamoService;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controladores de préstamos (RN-03, RN-04) y de estudiantes (RN-02) con los servicios simulados. */
@WebMvcTest({PrestamoController.class, EstudianteController.class})
class PrestamoYEstudianteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PrestamoService prestamoService;

    @MockitoBean
    private EstudianteService estudianteService;

    private Prestamo prestamo(String estado) {
        return new Prestamo(new Estudiante("Juan", "70000001", "ACTIVO"),
                new Libro("978-1", "Java", "Gosling", 2), LocalDate.of(2026, 11, 28), estado);
    }

    @Test
    @DisplayName("POST /api/prestamos válido → 201 y préstamo ACTIVO")
    void registraPrestamo() throws Exception {
        when(prestamoService.registrarPrestamo(1L, 1L)).thenReturn(prestamo("ACTIVO"));

        mockMvc.perform(post("/api/prestamos").param("estudianteId", "1").param("libroId", "1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.libro.ejemplaresDisponibles").value(2));
    }

    @Test
    @DisplayName("POST /api/prestamos sin ejemplares → 409 (ya no es 500)")
    void prestamoRechazadoPorRegla() throws Exception {
        when(prestamoService.registrarPrestamo(1L, 3L))
                .thenThrow(new ReglaNegocioException("No hay ejemplares disponibles"));

        mockMvc.perform(post("/api/prestamos").param("estudianteId", "1").param("libroId", "3"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("No hay ejemplares disponibles"));
    }

    @Test
    @DisplayName("POST /api/prestamos con estudiante inexistente → 404 (ya no es 500)")
    void prestamoEstudianteInexistente() throws Exception {
        when(prestamoService.registrarPrestamo(999L, 1L))
                .thenThrow(new RecursoNoEncontradoException("El estudiante no existe"));

        mockMvc.perform(post("/api/prestamos").param("estudianteId", "999").param("libroId", "1"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/prestamos con id no numérico → 400")
    void prestamoConIdNoNumerico() throws Exception {
        mockMvc.perform(post("/api/prestamos").param("estudianteId", "abc").param("libroId", "1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/prestamos/{id}/devolucion → 200 y DEVUELTO")
    void devuelveLibro() throws Exception {
        when(prestamoService.devolverLibro(5L)).thenReturn(prestamo("DEVUELTO"));

        mockMvc.perform(put("/api/prestamos/5/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"));
    }

    @Test
    @DisplayName("PUT /api/prestamos/{id}/devolucion inexistente → 404")
    void devolucionInexistente() throws Exception {
        when(prestamoService.devolverLibro(404L))
                .thenThrow(new RecursoNoEncontradoException("El préstamo no existe"));

        mockMvc.perform(put("/api/prestamos/404/devolucion"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/estudiantes válido → 201 y estado ACTIVO")
    void registraEstudiante() throws Exception {
        when(estudianteService.registrar(any(EstudianteRequest.class)))
                .thenReturn(new Estudiante("Juan Perez", "70000001", "ACTIVO"));

        mockMvc.perform(post("/api/estudiantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Juan Perez\",\"dni\":\"70000001\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    @DisplayName("POST /api/estudiantes sin DNI → 400")
    void estudianteSinDni() throws Exception {
        mockMvc.perform(post("/api/estudiantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Juan Perez\",\"dni\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles[0]").value("El DNI es obligatorio"));

        verify(estudianteService, never()).registrar(any(EstudianteRequest.class));
    }
}
