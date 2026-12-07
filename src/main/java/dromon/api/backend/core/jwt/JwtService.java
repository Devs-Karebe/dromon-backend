package dromon.api.backend.core.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import dromon.api.backend.core.exceptions.InvalidTokenException;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtProperties properties;
    private final RSAPrivateKey privateKey;
    private final RSAPublicKey publicKey;
    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtService(JwtProperties properties, JwtKeyLoader keyLoader) throws Exception {
        this.properties = properties;
        this.privateKey = keyLoader.loadPrivateKey(properties.getPrivateKeyLocation());
        this.publicKey = keyLoader.loadPublicKey(properties.getPublicKeyLocation());
        this.algorithm = Algorithm.RSA256(publicKey, privateKey);
        this.verifier = JWT.require(algorithm)
                .withIssuer(properties.getIssuer())
                .build();
    }

    public String generateToken(String subject) {
        Instant now = Instant.now();
        Instant expiration = now.plus(properties.getAccessTokenTtl());

        return JWT.create()
                .withIssuer(properties.getIssuer())
                .withSubject(subject)
                .withIssuedAt(now)
                .withExpiresAt(expiration)
                .withJWTId(UUID.randomUUID().toString())
                .sign(algorithm);
    }

    public DecodedJWT validateToken(String token) {
        try {
            return verifier.verify(token);
        } catch (JWTVerificationException e) {
            throw new InvalidTokenException("Invalid or expired token", e);
        }
    }

    public String extractSubject(String token) {
        DecodedJWT jwt = validateToken(token);
        return jwt.getSubject();
    }

    public Instant extractExpiration(String token) {
        DecodedJWT jwt = validateToken(token);
        return jwt.getExpiresAt().toInstant();
    }
}
