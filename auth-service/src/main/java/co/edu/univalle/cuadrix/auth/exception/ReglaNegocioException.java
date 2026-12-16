package co.edu.univalle.cuadrix.auth.exception;

/** 400: una regla de negocio no se cumple (por ejemplo, RF-09.R1). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
