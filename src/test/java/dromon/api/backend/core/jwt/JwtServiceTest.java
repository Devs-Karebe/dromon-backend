package dromon.api.backend.core.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import dromon.api.backend.core.exceptions.InvalidTokenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JwtServiceTest {

    @Mock
    private JwtProperties properties;

    @Mock
    private JwtKeyLoader keyLoader;

    private JwtService jwtService;
    private RSAPrivateKey testPrivateKey;
    private RSAPublicKey testPublicKey;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        testPrivateKey = (RSAPrivateKey) keyPair.getPrivate();
        testPublicKey = (RSAPublicKey) keyPair.getPublic();

        when(properties.getIssuer()).thenReturn("dromos-test");
        when(properties.getPrivateKeyLocation()).thenReturn("classpath:keys/test-private.pem");
        when(properties.getPublicKeyLocation()).thenReturn("classpath:keys/test-public.pem");
        when(properties.getAccessTokenTtl()).thenReturn(Duration.ofMinutes(15));

        when(keyLoader.loadPrivateKey(properties.getPrivateKeyLocation())).thenReturn(testPrivateKey);
        when(keyLoader.loadPublicKey(properties.getPublicKeyLocation())).thenReturn(testPublicKey);

        jwtService = new JwtService(properties, keyLoader);
    }

    @Test
    void generateToken_shouldReturnValidToken() {
        String subject = "user123";
        String token = jwtService.generateToken(subject);

        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    void validateToken_shouldReturnDecodedJWTForValidToken() {
        String subject = "user123";
        String token = jwtService.generateToken(subject);

        var decodedJWT = jwtService.validateToken(token);

        assertThat(decodedJWT).isNotNull();
        assertThat(decodedJWT.getSubject()).isEqualTo(subject);
        assertThat(decodedJWT.getIssuer()).isEqualTo("dromos-test");
    }

    @Test
    void validateToken_shouldThrowExceptionForExpiredToken() {
        String token = JWT.create()
                .withIssuer("dromos-test")
                .withSubject("user123")
                .withExpiresAt(Date.from(Instant.now().minusSeconds(3600)))
                .sign(Algorithm.RSA256(testPublicKey, testPrivateKey));

        assertThatThrownBy(() -> jwtService.validateToken(token))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("Invalid or expired token");
    }

    @Test
    void validateToken_shouldThrowExceptionForInvalidSignature() throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair differentKeyPair = keyGen.generateKeyPair();
        RSAPrivateKey differentPrivateKey = (RSAPrivateKey) differentKeyPair.getPrivate();

        String token = JWT.create()
                .withIssuer("dromos-test")
                .withSubject("user123")
                .sign(Algorithm.RSA256(testPublicKey, differentPrivateKey));

        assertThatThrownBy(() -> jwtService.validateToken(token))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("Invalid or expired token");
    }

    @Test
    void validateToken_shouldThrowExceptionForIncorrectIssuer() {
        String token = JWT.create()
                .withIssuer("wrong-issuer")
                .withSubject("user123")
                .sign(Algorithm.RSA256(testPublicKey, testPrivateKey));

        assertThatThrownBy(() -> jwtService.validateToken(token))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("Invalid or expired token");
    }

    @Test
    void extractSubject_shouldReturnCorrectSubject() {
        String subject = "user123";
        String token = jwtService.generateToken(subject);

        String extractedSubject = jwtService.extractSubject(token);

        assertThat(extractedSubject).isEqualTo(subject);
    }

    @Test
    void extractExpiration_shouldReturnExpirationTime() {
        String token = jwtService.generateToken("user123");

        Instant expiration = jwtService.extractExpiration(token);

        assertThat(expiration).isNotNull();
        assertThat(expiration).isAfter(Instant.now());
    }
}
