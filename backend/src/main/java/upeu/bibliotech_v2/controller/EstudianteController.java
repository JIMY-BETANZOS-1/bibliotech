package upeu.bibliotech_v2.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import upeu.bibliotech_v2.dto.EstudianteRequest;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.service.EstudianteService;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/estudiantes")
public class EstudianteController {

    private final EstudianteService estudianteService;

    public EstudianteController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    @PostMapping
    public ResponseEntity<Estudiante> registrar(@Valid @RequestBody EstudianteRequest solicitud) {
        Estudiante estudiante = estudianteService.registrar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(estudiante);
    }
}
