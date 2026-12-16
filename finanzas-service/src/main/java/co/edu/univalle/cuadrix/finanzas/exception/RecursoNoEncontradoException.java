package co.edu.univalle.cuadrix.finanzas.exception;

/** 404: el recurso no existe o pertenece a otro usuario (G-03, G-04). */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
