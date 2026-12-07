package dromon.api.backend.modules.authorization.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Component
public class AuthorizationCodeSecurity {

    private static final String ALGORITHM = "HmacSHA256";

    private final SecureRandom secureRandom = new SecureRandom();
    private final SecretKeySpec secretKey;

    public AuthorizationCodeSecurity(
            @Value("${authorization.code.secret}")
            String secret
    ) {
        byte[] key = Base64.getDecoder().decode(secret);

        if (key.length < 32) {
            throw new IllegalArgumentException(
                    "A chave de autorização deve possuir pelo menos 32 bytes."
            );
        }

        this.secretKey = new SecretKeySpec(key, ALGORITHM);
    }

    public String generate() {
        return String.format(
                Locale.ROOT,
                "%06d",
                secureRandom.nextInt(1_000_000)
        );
    }

    public String mac(String code) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);

            mac.init(secretKey);

            byte[] result = mac.doFinal(
                    code.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(result);

        } catch (GeneralSecurityException exception) {

            throw new IllegalStateException(
                    "Erro ao proteger código de autorização.",
                    exception
            );
        }
    }
}
