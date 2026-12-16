package co.edu.univalle.cuadrix.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Valida el JWT que emite auth-service (G-04): firma HS256 con la misma clave (JWT_SECRET)
 * y vencimiento (RNF-04). Si es válido, devuelve el id del usuario (claim "sub").
 */
@Component
public class JwtValidador {

    private final SecretKey clave;

    public JwtValidador(@Value("${jwt.secret}") String secreto) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres");
        }
        this.clave = new SecretKeySpec(bytes, "HmacSHA256");
    }

    /**
     * @return el id del usuario del token.
     * @throws JwtException si la firma no coincide, el token está alterado, mal formado o vencido.
     */
    public Long usuarioId(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        try {
            return Long.valueOf(claims.getSubject());
        } catch (NumberFormatException e) {
            throw new JwtException("El token no trae un usuario válido", e);
        }
    }
}
