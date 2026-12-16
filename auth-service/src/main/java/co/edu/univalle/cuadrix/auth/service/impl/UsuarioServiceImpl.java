package co.edu.univalle.cuadrix.auth.service.impl;

import co.edu.univalle.cuadrix.auth.dto.ActualizarUsuarioRequest;
import co.edu.univalle.cuadrix.auth.dto.CambioPasswordRequest;
import co.edu.univalle.cuadrix.auth.dto.LoginRequest;
import co.edu.univalle.cuadrix.auth.dto.LoginResponse;
import co.edu.univalle.cuadrix.auth.dto.RegistroRequest;
import co.edu.univalle.cuadrix.auth.dto.UsuarioResponse;
import co.edu.univalle.cuadrix.auth.entity.Usuario;
import co.edu.univalle.cuadrix.auth.exception.ConflictoException;
import co.edu.univalle.cuadrix.auth.exception.CredencialesInvalidasException;
import co.edu.univalle.cuadrix.auth.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.auth.exception.ReglaNegocioException;
import co.edu.univalle.cuadrix.auth.mapper.UsuarioMapper;
import co.edu.univalle.cuadrix.auth.repository.UsuarioRepository;
import co.edu.univalle.cuadrix.auth.service.JwtService;
import co.edu.univalle.cuadrix.auth.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioServiceImpl.class);

    /** RF-02.R1: el mismo mensaje si el correo no existe o si la contraseña no coincide. */
    static final String CREDENCIALES_INVALIDAS = "Correo o contraseña incorrectos";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioMapper mapper;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                              JwtService jwtService, UsuarioMapper mapper) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    /**
     * RF-01: el correo se guarda sin espacios y en minúsculas, es único (RF-01.R1, 409)
     * y la contraseña se guarda con BCrypt (RF-01.R2).
     */
    @Override
    public UsuarioResponse registrar(RegistroRequest request) {
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException("Ese correo ya está registrado");
        }
        String hash = passwordEncoder.encode(request.password());
        Usuario guardado = usuarioRepository.save(mapper.toEntity(request.nombre().trim(), email, hash));
        log.info("Usuario registrado con id {}", guardado.getId());
        return mapper.toResponse(guardado);
    }

    /** RF-02.R1 y RF-02.R2: valida las credenciales y emite el JWT. */
    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(request.email()))
                .orElseThrow(() -> new CredencialesInvalidasException(CREDENCIALES_INVALIDAS));
        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException(CREDENCIALES_INVALIDAS);
        }
        JwtService.TokenEmitido token = jwtService.generar(usuario);
        return new LoginResponse(token.token(), token.expiraEn(), mapper.toResponse(usuario));
    }

    /** RF-02.R5: datos del usuario del token (GET /me). */
    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long usuarioId) {
        return mapper.toResponse(buscar(usuarioId));
    }

    /** RF-02.R5: cambiar el nombre (PUT /me). El correo no se puede cambiar (sección 11). */
    @Override
    public UsuarioResponse actualizar(Long usuarioId, ActualizarUsuarioRequest request) {
        Usuario usuario = buscar(usuarioId);
        usuario.setNombre(request.nombre().trim());
        return mapper.toResponse(usuario);
    }

    /**
     * RF-03.R1: con la contraseña actual correcta se guarda la nueva con BCrypt.
     * Si la actual no coincide responde 400 y no cambia nada (RF-03.CA2).
     */
    @Override
    public void cambiarPassword(Long usuarioId, CambioPasswordRequest request) {
        Usuario usuario = buscar(usuarioId);
        if (!passwordEncoder.matches(request.actual(), usuario.getPasswordHash())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta");
        }
        usuario.setPasswordHash(passwordEncoder.encode(request.nueva()));
        log.info("Usuario {} cambió su contraseña", usuarioId);
    }

    private Usuario buscar(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    /** RF-01: " Ana@Correo.COM " → "ana@correo.com". */
    static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
