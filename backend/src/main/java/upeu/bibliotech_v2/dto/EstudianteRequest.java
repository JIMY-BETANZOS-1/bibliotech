package upeu.bibliotech_v2.dto;

import jakarta.validation.constraints.NotBlank;

/** Datos para registrar un estudiante (RN-02). */
public record EstudianteRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "El DNI es obligatorio") String dni) {
}
