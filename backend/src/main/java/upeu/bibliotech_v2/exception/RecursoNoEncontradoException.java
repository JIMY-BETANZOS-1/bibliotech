package upeu.bibliotech_v2.exception;

/** Se lanza cuando un recurso pedido (libro, estudiante, préstamo) no existe. Se responde con HTTP 404. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
