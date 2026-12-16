package co.edu.univalle.cuadrix.auth.exception;

/** 401: correo o contraseña incorrectos, con el mismo mensaje en los dos casos (RF-02.R1). */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
