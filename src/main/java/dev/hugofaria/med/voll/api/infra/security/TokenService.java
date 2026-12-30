package dev.hugofaria.med.voll.api.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import dev.hugofaria.med.voll.api.domain.usuario.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TokenService {

    // HS256 needs a key of at least 256 bits
    private static final int TAMANHO_MINIMO_SEGREDO = 32;

    private final String secret;

    public TokenService(@Value("${api.security.token.secret}") String secret) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < TAMANHO_MINIMO_SEGREDO) {
            throw new IllegalStateException(
                    "api.security.token.secret (JWT_SECRET) deve ter pelo menos " + TAMANHO_MINIMO_SEGREDO + " bytes");
        }
        this.secret = secret;
    }

    public String gerarToken(Usuario usuario) {
        try {
            var algorithm = Algorithm.HMAC256(secret);

            return JWT.create()
                    .withIssuer("API Voll.med")
                    .withSubject(usuario.getLogin())
                    .withExpiresAt(dataExpericacao())
                    .sign(algorithm);

        } catch (JWTCreationException exception) {
            throw new RuntimeException("Erro ao gerar token JWT", exception);
        }
    }

    /**
     * @throws JWTVerificationException if the token is malformed, forged or expired
     */
    public String getSubject(String tokenJWT) {
        return JWT.require(Algorithm.HMAC256(secret))
                .withIssuer("API Voll.med")
                .build()
                .verify(tokenJWT)
                .getSubject();
    }

    private Instant dataExpericacao() {
        return Instant.now().plus(1, ChronoUnit.HOURS);
    }
}
