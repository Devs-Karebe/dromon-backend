package dromon.api.backend.modules.identity.dtos;

import dromon.api.backend.modules.identity.enums.UserRole;

import java.time.Instant;
import java.util.UUID;

public record LoginUserRes(
        UUID userId,
        String login,
        UserRole role,
        String accessToken,
        String tokenType,
        Instant expiresAt,
        boolean mustChangePassword
) {
    @Override
    public String toString() {
        return "LoginUserRes[REDACTED]";
    }
}