package upeu.bibliotech_v2.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import upeu.bibliotech_v2.controller.LibroController;
import upeu.bibliotech_v2.dto.LibroRequest;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.service.LibroService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** @WebMvcTest + MockMvc sobre el controlador de libros: 200, 201, 400, 404 (y 409). */
@WebMvcTest(LibroController.class)
class LibroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LibroService libroService;

    private static final String CUERPO_VALIDO =
            "{\"isbn\":\"978-1\",\"titulo\":\"Java\",\"autor\":\"Gosling\",\"ejemplaresDisponibles\":3}";

    @Test
    @DisplayName("GET /api/libros → 200 con la lista y el estado calculado")
    void listaLibros() throws Exception {
        when(libroService.listar()).thenReturn(List.of(
                new Libro("978-1", "Java", "Gosling", 3),
                new Libro("978-2", "Datos", "Autor", 0)));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].estado").value("DISPONIBLE"))
                .andExpect(jsonPath("$[1].estado").value("NO DISPONIBLE"));
    }

    @Test
    @DisplayName("POST /api/libros con datos válidos → 201")
    void registraLibro() throws Exception {
        when(libroService.registrar(any(LibroRequest.class)))
                .thenReturn(new Libro("978-1", "Java", "Gosling", 3));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value("978-1"));
    }

    @Test
    @DisplayName("POST /api/libros sin ISBN y con ejemplares negativos → 400 con detalles")
    void rechazaDatosInvalidos() throws Exception {
        String invalido = "{\"isbn\":\"\",\"titulo\":\"Java\",\"autor\":\"Gosling\",\"ejemplaresDisponibles\":-1}";

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Datos inválidos"))
                .andExpect(jsonPath("$.detalles.length()").value(2));

        verify(libroService, never()).registrar(any(LibroRequest.class));
    }

    @Test
    @DisplayName("POST /api/libros con JSON ilegible → 400")
    void rechazaJsonIlegible() throws Exception {
        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{esto no es json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/libros/{id} existente → 200 con el libro")
    void obtieneLibroPorId() throws Exception {
        // Arrange
        when(libroService.buscarPorId(1L)).thenReturn(new Libro("978-1", "Java", "Gosling", 3));

        // Act + Assert
        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("978-1"))
                .andExpect(jsonPath("$.estado").value("DISPONIBLE"));
        verify(libroService).buscarPorId(1L);
    }

    @Test
    @DisplayName("GET /api/libros/{id} inexistente → 404")
    void libroNoEncontrado() throws Exception {
        when(libroService.buscarPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("El libro no existe"));

        mockMvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El libro no existe"));
    }

    @Test
    @DisplayName("POST /api/libros con ISBN repetido → 409")
    void isbnRepetido() throws Exception {
        when(libroService.registrar(any(LibroRequest.class)))
                .thenThrow(new ReglaNegocioException("Ya existe un libro con el ISBN 978-1"));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO))
                .andExpect(status().isConflict());
    }
}
