package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;

import java.time.LocalDate;

@Service
public class PrestamoService {

    public static final String ACTIVO = "ACTIVO";
    public static final String DEVUELTO = "DEVUELTO";
    public static final int MAXIMO_PRESTAMOS_ACTIVOS = 3;

    private final EstudianteRepository estudianteRepository;
    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;

    public PrestamoService(
            EstudianteRepository estudianteRepository,
            LibroRepository libroRepository,
            PrestamoRepository prestamoRepository) {

        this.estudianteRepository = estudianteRepository;
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
    }

    /**
     * RN-03. Decisiones, en este orden:
     * D1 ¿el libro existe?  D2 ¿tiene ejemplares?  D3 ¿el estudiante está ACTIVO?  D4 ¿tiene menos de 3 préstamos activos?
     * V(G) = 4 decisiones + 1 = 5 caminos independientes.
     */
    @Transactional
    public Prestamo registrarPrestamo(Long estudianteId, Long libroId) {

        Libro libro = libroRepository.findById(libroId).orElse(null);
        if (libro == null) {                                                       // D1
            throw new RecursoNoEncontradoException("El libro no existe");
        }

        if (libro.getEjemplaresDisponibles() <= 0) {                               // D2
            throw new ReglaNegocioException("No hay ejemplares disponibles");
        }

        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El estudiante no existe"));

        if (!Estudiante.ACTIVO.equals(estudiante.getEstado())) {                   // D3
            throw new ReglaNegocioException("El estudiante no está activo");
        }

        long prestamosActivos =
                prestamoRepository.countByEstudianteIdAndEstado(estudianteId, ACTIVO);
        if (prestamosActivos >= MAXIMO_PRESTAMOS_ACTIVOS) {                        // D4
            throw new ReglaNegocioException("El estudiante ya tiene 3 préstamos activos");
        }

        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() - 1);
        libroRepository.save(libro);

        Prestamo prestamo = new Prestamo(estudiante, libro, LocalDate.now(), ACTIVO);
        return prestamoRepository.save(prestamo);
    }

    /**
     * RN-04. Decisiones: D1 ¿el préstamo existe?  D2 ¿está ACTIVO?
     * V(G) = 2 + 1 = 3 caminos independientes.
     */
    @Transactional
    public Prestamo devolverLibro(Long prestamoId) {

        Prestamo prestamo = prestamoRepository.findById(prestamoId).orElse(null);
        if (prestamo == null) {                                                    // D1
            throw new RecursoNoEncontradoException("El préstamo no existe");
        }

        if (!ACTIVO.equals(prestamo.getEstado())) {                                // D2
            throw new ReglaNegocioException("El préstamo ya fue devuelto");
        }

        Libro libro = prestamo.getLibro();
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() + 1);
        libroRepository.save(libro);

        prestamo.setEstado(DEVUELTO);
        return prestamoRepository.save(prestamo);
    }
}
