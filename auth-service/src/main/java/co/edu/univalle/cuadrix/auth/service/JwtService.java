package co.edu.univalle.cuadrix.auth.service;

import co.edu.univalle.cuadrix.auth.entity.Usuario;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * Emite el JWT del login (G-04): HS256, sub = id del usuario, claims email y nombre,
 * y vencimiento a los 15 minutos (RNF-04). El gateway lo valida con la misma clave (CDW-11).
 */
@Service
public class JwtService {

    /** Token firmado y el instante en que vence. */
    public record TokenEmitido(String token, Instant expiraEn) {
    }

    private final SecretKey clave;
    private final Duration duracion;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.expiracion-minutos:15}") long minutos) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            // jjwt exige al menos 256 bits para HS256 (error típico 13 del prompt maestro).
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres");
        }
        this.clave = new SecretKeySpec(bytes, "HmacSHA256");
        this.duracion = Duration.ofMinutes(minutos);
    }

    public TokenEmitido generar(Usuario usuario) {
        Instant ahora = Instant.now();
        Instant vence = ahora.plus(duracion);
        String token = Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim("email", usuario.getEmail())
                .claim("nombre", usuario.getNombre())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(vence))
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
        return new TokenEmitido(token, vence);
    }
}
