package co.edu.univalle.cuadrix.auth.service;

import co.edu.univalle.cuadrix.auth.dto.ActualizarUsuarioRequest;
import co.edu.univalle.cuadrix.auth.dto.CambioPasswordRequest;
import co.edu.univalle.cuadrix.auth.dto.LoginRequest;
import co.edu.univalle.cuadrix.auth.dto.LoginResponse;
import co.edu.univalle.cuadrix.auth.dto.RegistroRequest;
import co.edu.univalle.cuadrix.auth.dto.UsuarioResponse;

/** Casos de uso del usuario: registro, login, datos propios y cambio de contraseña (RF-01, RF-02, RF-03). */
public interface UsuarioService {

    UsuarioResponse registrar(RegistroRequest request);

    LoginResponse login(LoginRequest request);

    UsuarioResponse obtener(Long usuarioId);

    UsuarioResponse actualizar(Long usuarioId, ActualizarUsuarioRequest request);

    void cambiarPassword(Long usuarioId, CambioPasswordRequest request);
}
