package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import upeu.bibliotech_v2.dto.EstudianteRequest;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.repository.EstudianteRepository;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    /** RN-02: DNI único; el estado inicial es ACTIVO. */
    public Estudiante registrar(EstudianteRequest solicitud) {
        String dni = solicitud.dni().trim();

        if (estudianteRepository.existsByDni(dni)) {
            throw new ReglaNegocioException("Ya existe un estudiante con el DNI " + dni);
        }

        Estudiante estudiante = new Estudiante(
                solicitud.nombre().trim(), dni, Estudiante.ACTIVO);

        return estudianteRepository.save(estudiante);
    }
}
