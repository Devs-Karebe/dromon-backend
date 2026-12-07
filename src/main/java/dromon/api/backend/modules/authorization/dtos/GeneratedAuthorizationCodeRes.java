package dromon.api.backend.modules.authorization.dtos;


import dromon.api.backend.modules.authorization.enums.PeriodKind;

import java.time.Instant;
import java.util.UUID;

public record GeneratedAuthorizationCodeRes(
        UUID id,
        String code,
        PeriodKind periodKind,
        Instant validFrom,
        Instant expiresAt
) {

    @Override
    public String toString() {
        return "GeneratedAuthorizationCodeResponse[REDACTED]";
    }
}
