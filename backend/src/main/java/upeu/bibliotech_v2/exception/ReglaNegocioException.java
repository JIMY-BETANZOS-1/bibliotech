package upeu.bibliotech_v2.exception;

/** Se lanza cuando se incumple una regla de negocio (RN-01 a RN-04). Se responde con HTTP 409. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
