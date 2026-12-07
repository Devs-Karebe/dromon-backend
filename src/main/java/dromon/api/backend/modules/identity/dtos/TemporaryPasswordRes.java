package dromon.api.backend.modules.identity.dtos;

import java.util.UUID;

public record TemporaryPasswordRes(
        UUID userId,
        String temporaryPassword
) {
    @Override
    public String toString() {
        return "TemporaryPasswordResponse[REDACTED]";
    }
}