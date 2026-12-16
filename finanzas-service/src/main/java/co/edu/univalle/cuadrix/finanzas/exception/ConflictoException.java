package co.edu.univalle.cuadrix.finanzas.exception;

/** 409: correo duplicado, recurso en uso o registro repetido (G-03, G-06). */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
