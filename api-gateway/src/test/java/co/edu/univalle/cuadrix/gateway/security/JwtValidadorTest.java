package co.edu.univalle.cuadrix.gateway.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Criterios de CDW-11: token válido, alterado, vencido y firmado con otra clave. */
public class JwtValidadorTest {

    public static final String CLAVE = "clave-solo-para-desarrollo-cuadrix-2026-minimo-32";

    private final JwtValidador validador = new JwtValidador(CLAVE);

    /** Genera un token igual al de auth-service (JwtService). */
    public static String token(String clave, String sub, Instant vence) {
        return Jwts.builder()
                .subject(sub)
                .claim("email", "demo@cuadrix.co")
                .claim("nombre", "Usuario Demo")
                .issuedAt(Date.from(vence.minusSeconds(900)))
                .expiration(Date.from(vence))
                .signWith(new SecretKeySpec(clave.getBytes(StandardCharsets.UTF_8), "HmacSHA256"), Jwts.SIG.HS256)
                .compact();
    }

    @Test
    void usuarioId_tokenValido_devuelveElSub() {
        String token = token(CLAVE, "1", Instant.now().plusSeconds(900));
        assertThat(validador.usuarioId(token)).isEqualTo(1L);
    }

    @Test
    void usuarioId_tokenAlterado_lanzaExcepcion() {
        // dado: se cambia un carácter de la firma
        String token = token(CLAVE, "1", Instant.now().plusSeconds(900));
        char ultimo = token.charAt(token.length() - 1);
        String alterado = token.substring(0, token.length() - 1) + (ultimo == 'A' ? 'B' : 'A');

        assertThatThrownBy(() -> validador.usuarioId(alterado)).isInstanceOf(JwtException.class);
    }

    @Test
    void usuarioId_tokenVencido_lanzaExcepcion() {
        String token = token(CLAVE, "1", Instant.now().minusSeconds(60));
        assertThatThrownBy(() -> validador.usuarioId(token)).isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void usuarioId_firmadoConOtraClave_lanzaExcepcion() {
        String token = token("otra-clave-distinta-de-la-del-gateway-0123456789", "1", Instant.now().plusSeconds(900));
        assertThatThrownBy(() -> validador.usuarioId(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void constructor_claveCorta_fallaAlArrancar() {
        assertThatThrownBy(() -> new JwtValidador("corta")).isInstanceOf(IllegalStateException.class);
    }
}
