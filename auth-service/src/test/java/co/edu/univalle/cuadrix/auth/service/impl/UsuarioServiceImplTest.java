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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas obligatorias de RF-01, reglas de RF-02 (CDW-10) y cambio de contraseña de RF-03 (CDW-17). */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Spy
    private UsuarioMapper mapper = new UsuarioMapper();

    @InjectMocks
    private UsuarioServiceImpl service;

    private static Usuario usuario(Long id, String email, String hash) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombre("Ana Pérez");
        u.setEmail(email);
        u.setPasswordHash(hash);
        return u;
    }

    // ---------- RF-01 · Registro ----------

    @Test
    void registrar_datosValidos_guardaConPasswordCodificada() {
        // dado: un correo nuevo
        when(usuarioRepository.existsByEmail("ana@correo.com")).thenReturn(false);
        when(passwordEncoder.encode("Clave1234")).thenReturn("$2a$10$hashDePrueba");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });

        // cuando: se registra
        UsuarioResponse respuesta = service.registrar(new RegistroRequest("Ana Pérez", "ana@correo.com", "Clave1234"));

        // entonces: se guarda el hash, nunca la contraseña en texto plano (RF-01.R2)
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("$2a$10$hashDePrueba").isNotEqualTo("Clave1234");
        assertThat(respuesta).isEqualTo(new UsuarioResponse(7L, "Ana Pérez", "ana@correo.com"));
    }

    @Test
    void registrar_correoDuplicado_lanzaConflicto() {
        // dado: el correo ya existe
        when(usuarioRepository.existsByEmail("ana@correo.com")).thenReturn(true);

        // cuando / entonces: 409 y no se guarda nada (RF-01.R1)
        assertThatThrownBy(() -> service.registrar(new RegistroRequest("Ana", "ana@correo.com", "Clave1234")))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ese correo ya está registrado");
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrar_correoConMayusculasYEspacios_seNormaliza() {
        // dado: un correo con mayúsculas y espacios
        when(usuarioRepository.existsByEmail("ana@correo.com")).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("$2a$10$hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        // cuando: se registra
        service.registrar(new RegistroRequest("  Ana  ", "  Ana@Correo.COM ", "Clave1234"));

        // entonces: se busca y se guarda normalizado (sin espacios y en minúsculas)
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("ana@correo.com");
        assertThat(captor.getValue().getNombre()).isEqualTo("Ana");
    }

    @Test
    void registrar_correoDuplicadoConOtrasMayusculas_lanzaConflicto() {
        // dado: "ana@correo.com" ya existe y llega "ANA@correo.com" (RF-01.CA2)
        when(usuarioRepository.existsByEmail("ana@correo.com")).thenReturn(true);

        // cuando / entonces
        assertThatThrownBy(() -> service.registrar(new RegistroRequest("Ana", "ANA@correo.com", "Clave1234")))
                .isInstanceOf(ConflictoException.class);
    }

    // ---------- RF-02 · Inicio de sesión ----------

    @Test
    void login_credencialesCorrectas_devuelveTokenYUsuario() {
        // dado: un usuario con esa contraseña
        Usuario u = usuario(1L, "demo@cuadrix.co", "$2a$10$hash");
        Instant vence = Instant.parse("2026-12-15T20:15:00Z");
        when(usuarioRepository.findByEmail("demo@cuadrix.co")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("Demo1234", "$2a$10$hash")).thenReturn(true);
        when(jwtService.generar(u)).thenReturn(new JwtService.TokenEmitido("token.jwt.firmado", vence));

        // cuando: inicia sesión con el correo en mayúsculas
        LoginResponse respuesta = service.login(new LoginRequest("Demo@Cuadrix.co", "Demo1234"));

        // entonces: recibe el token, el vencimiento y sus datos, sin la contraseña (RF-02.R2)
        assertThat(respuesta.token()).isEqualTo("token.jwt.firmado");
        assertThat(respuesta.expiraEn()).isEqualTo(vence);
        assertThat(respuesta.usuario()).isEqualTo(new UsuarioResponse(1L, "Ana Pérez", "demo@cuadrix.co"));
    }

    @Test
    void login_correoInexistente_lanzaCredencialesInvalidas() {
        // dado: el correo no existe
        when(usuarioRepository.findByEmail("nadie@correo.com")).thenReturn(Optional.empty());

        // cuando / entonces: el mensaje es el único de RF-02.R1
        assertThatThrownBy(() -> service.login(new LoginRequest("nadie@correo.com", "Clave1234")))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("Correo o contraseña incorrectos");
    }

    @Test
    void login_passwordIncorrecta_lanzaCredencialesInvalidasConElMismoMensaje() {
        // dado: el correo existe pero la contraseña no coincide
        when(usuarioRepository.findByEmail("demo@cuadrix.co")).thenReturn(Optional.of(usuario(1L, "demo@cuadrix.co", "$2a$10$hash")));
        when(passwordEncoder.matches("Otra1234", "$2a$10$hash")).thenReturn(false);

        // cuando / entonces: mismo mensaje que si el correo no existiera (RF-02.R1)
        assertThatThrownBy(() -> service.login(new LoginRequest("demo@cuadrix.co", "Otra1234")))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("Correo o contraseña incorrectos");
        verify(jwtService, never()).generar(any());
    }

    // ---------- RF-02.R5 · Datos propios ----------

    @Test
    void actualizar_nombreValido_cambiaElNombre() {
        // dado: el usuario existe
        Usuario u = usuario(1L, "demo@cuadrix.co", "$2a$10$hash");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(u));

        // cuando: cambia su nombre
        UsuarioResponse respuesta = service.actualizar(1L, new ActualizarUsuarioRequest("  Ana María "));

        // entonces: queda sin espacios sobrantes
        assertThat(respuesta.nombre()).isEqualTo("Ana María");
        assertThat(u.getNombre()).isEqualTo("Ana María");
    }

    @Test
    void obtener_usuarioInexistente_lanzaNoEncontrado() {
        // dado: el id no existe
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        // cuando / entonces
        assertThatThrownBy(() -> service.obtener(99L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    // ---------- RF-03 · Cambio de contraseña ----------

    @Test
    void cambiarPassword_actualIncorrecta_lanzaReglaNegocioYNoCambiaNada() {
        // dado: la contraseña actual no coincide
        Usuario u = usuario(1L, "demo@cuadrix.co", "$2a$10$hashViejo");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("Equivocada1", "$2a$10$hashViejo")).thenReturn(false);

        // cuando / entonces: 400 con el mensaje de RF-03.R1 y el hash sigue igual (RF-03.CA2)
        assertThatThrownBy(() -> service.cambiarPassword(1L, new CambioPasswordRequest("Equivocada1", "Nueva1234")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("La contraseña actual no es correcta");
        assertThat(u.getPasswordHash()).isEqualTo("$2a$10$hashViejo");
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void cambiarPassword_actualCorrecta_guardaLaNuevaCodificada() {
        // dado: la contraseña actual coincide
        Usuario u = usuario(1L, "demo@cuadrix.co", "$2a$10$hashViejo");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("Demo1234", "$2a$10$hashViejo")).thenReturn(true);
        when(passwordEncoder.encode("Nueva1234")).thenReturn("$2a$10$hashNuevo");

        // cuando: la cambia
        service.cambiarPassword(1L, new CambioPasswordRequest("Demo1234", "Nueva1234"));

        // entonces: queda guardado el hash de la nueva (RF-03.CA1)
        assertThat(u.getPasswordHash()).isEqualTo("$2a$10$hashNuevo");
    }
}
