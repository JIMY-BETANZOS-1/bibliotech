package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import upeu.bibliotech_v2.dto.LibroRequest;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.repository.LibroRepository;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    public Libro buscarPorId(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El libro no existe"));
    }

    /** RN-01: ISBN único; título, autor y ejemplares ya validados en la entrada. */
    public Libro registrar(LibroRequest solicitud) {
        String isbn = solicitud.isbn().trim();

        if (libroRepository.existsByIsbn(isbn)) {
            throw new ReglaNegocioException("Ya existe un libro con el ISBN " + isbn);
        }

        Libro libro = new Libro(
                isbn,
                solicitud.titulo().trim(),
                solicitud.autor().trim(),
                solicitud.ejemplaresDisponibles());

        return libroRepository.save(libro);
    }
}
