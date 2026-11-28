package upeu.bibliotech_v2.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Datos para registrar un libro (RN-01). */
public record LibroRequest(
        @NotBlank(message = "El ISBN es obligatorio") String isbn,
        @NotBlank(message = "El título es obligatorio") String titulo,
        @NotBlank(message = "El autor es obligatorio") String autor,
        @NotNull(message = "Los ejemplares son obligatorios")
        @Min(value = 0, message = "Los ejemplares no pueden ser negativos") Integer ejemplaresDisponibles) {
}
