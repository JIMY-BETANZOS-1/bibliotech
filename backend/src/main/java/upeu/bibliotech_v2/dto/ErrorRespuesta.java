package upeu.bibliotech_v2.dto;

import java.util.List;

/** Cuerpo uniforme de las respuestas de error de la API. */
public record ErrorRespuesta(int status, String error, String mensaje, List<String> detalles) {
}
