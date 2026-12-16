package co.edu.univalle.cuadrix.auth.service;

import co.edu.univalle.cuadrix.auth.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

/**
 * CDW-32 · JwtService (G-04, RNF-04): el token que emite auth-service es válido con la misma clave,
 * vence a los 15 minutos y se rechaza si está vencido o si se altera la firma.
 * Se valida igual que lo hace el gateway (JwtValidador): HS256 con la clave compartida.
 */
class JwtServiceTest {

    private static final String CLAVE = "clave-solo-para-desarrollo-cuadrix-2026-minimo-32";
    private static final SecretKey LLAVE = new SecretKeySpec(CLAVE.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

    private static Usuario usuario() {
        Usuario u = new Usuario();
        u.setId(7L);
        u.setNombre("Ana Pérez");
        u.setEmail("ana@correo.co");
        return u;
    }

    private static Claims leer(String token, SecretKey llave) {
        return Jwts.parser().verifyWith(llave).build().parseSignedClaims(token).getPayload();
    }

    @Test
    void generar_tokenValido_traeSubEmailYNombre() {
        JwtService service = new JwtService(CLAVE, 15);

        JwtService.TokenEmitido emitido = service.generar(usuario());
        Claims claims = leer(emitido.token(), LLAVE);

        assertThat(claims.getSubject()).isEqualTo("7");
        assertThat(claims.get("email", String.class)).isEqualTo("ana@correo.co");
        assertThat(claims.get("nombre", String.class)).isEqualTo("Ana Pérez");
        // La contraseña nunca viaja en el token (RNF-03).
        assertThat(claims).doesNotContainKey("password").doesNotContainKey("passwordHash");
    }

    @Test
    void generar_venceALos15Minutos() {
        JwtService service = new JwtService(CLAVE, 15);
        Instant antes = Instant.now();

        JwtService.TokenEmitido emitido = service.generar(usuario());

        assertThat(Duration.between(antes, emitido.expiraEn()).toSeconds()).isCloseTo(900L, within(2L));
        // El exp del token coincide con expiraEn (al segundo: JWT no guarda milisegundos).
        Instant exp = leer(emitido.token(), LLAVE).getExpiration().toInstant();
        assertThat(exp.getEpochSecond()).isEqualTo(emitido.expiraEn().getEpochSecond());
    }

    @Test
    void tokenVencido_seRechaza() {
        // dado un token emitido con duración 0: vence en el mismo instante en que se crea
        JwtService service = new JwtService(CLAVE, 0);
        String token = service.generar(usuario()).token();

        assertThatThrownBy(() -> leer(token, LLAVE)).isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void firmaAlterada_seRechaza() {
        String token = new JwtService(CLAVE, 15).generar(usuario()).token();
        // se cambia un carácter en medio de la firma (no el último, que puede tener bits de relleno)
        int i = token.lastIndexOf('.') + 5;
        String alterado = token.substring(0, i) + (token.charAt(i) == 'A' ? 'B' : 'A') + token.substring(i + 1);

        assertThatThrownBy(() -> leer(alterado, LLAVE)).isInstanceOf(SignatureException.class);
    }

    @Test
    void firmadoConOtraClave_seRechaza() {
        String token = new JwtService("otra-clave-distinta-de-la-compartida-0123456789", 15).generar(usuario()).token();

        assertThatThrownBy(() -> leer(token, LLAVE)).isInstanceOf(SignatureException.class);
    }

    @Test
    void claveCorta_fallaAlArrancar() {
        assertThatThrownBy(() -> new JwtService("corta", 15))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 caracteres");
    }
}
