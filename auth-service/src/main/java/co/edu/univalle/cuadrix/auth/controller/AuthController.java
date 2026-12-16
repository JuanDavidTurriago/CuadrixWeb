package co.edu.univalle.cuadrix.auth.controller;

import co.edu.univalle.cuadrix.auth.dto.ActualizarUsuarioRequest;
import co.edu.univalle.cuadrix.auth.dto.CambioPasswordRequest;
import co.edu.univalle.cuadrix.auth.dto.LoginRequest;
import co.edu.univalle.cuadrix.auth.dto.LoginResponse;
import co.edu.univalle.cuadrix.auth.dto.RegistroRequest;
import co.edu.univalle.cuadrix.auth.dto.UsuarioResponse;
import co.edu.univalle.cuadrix.auth.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API de usuarios (sección 7: /api/auth).
 * X-Usuario-Id lo pone el gateway a partir del token (G-04); por eso se oculta en Swagger.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión, datos del usuario y contraseña")
public class AuthController {

    private final UsuarioService service;

    public AuthController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/registro")
    @SecurityRequirements
    @Operation(summary = "Registrar un usuario (RF-01, pública)")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(request));
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Iniciar sesión y obtener el JWT (RF-02, pública)")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Datos del usuario del token (RF-02.R5)")
    public UsuarioResponse obtener(@Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.obtener(usuarioId);
    }

    @PutMapping("/me")
    @Operation(summary = "Cambiar el nombre del usuario (RF-02.R5)")
    public UsuarioResponse actualizar(@Valid @RequestBody ActualizarUsuarioRequest request,
                                      @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.actualizar(usuarioId, request);
    }

    @PutMapping("/me/password")
    @Operation(summary = "Cambiar la contraseña (RF-03.R1); 204 si funciona")
    public ResponseEntity<Void> cambiarPassword(@Valid @RequestBody CambioPasswordRequest request,
                                                @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        service.cambiarPassword(usuarioId, request);
        return ResponseEntity.noContent().build();
    }
}
