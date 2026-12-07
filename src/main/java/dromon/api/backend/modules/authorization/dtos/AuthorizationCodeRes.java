package dromon.api.backend.modules.authorization.dtos;


import dromon.api.backend.modules.authorization.domain.AuthorizationCode;
import dromon.api.backend.modules.authorization.enums.PeriodKind;

import java.time.Instant;
import java.util.UUID;

public record AuthorizationCodeRes(
        UUID id,
        UUID issuedBy,
        PeriodKind periodKind,
        Instant validFrom,
        Instant expiresAt,
        Instant revokedAt,
        boolean valid,
        boolean expired,
        boolean revoked,
        Instant createdAt,
        Instant updatedAt
) {

    public static AuthorizationCodeRes from(
            AuthorizationCode authorizationCode,
            Instant now
    ) {
        return new AuthorizationCodeRes(
                authorizationCode.getId(),
                authorizationCode.getIssuedBy(),
                authorizationCode.getPeriodKind(),
                authorizationCode.getValidFrom(),
                authorizationCode.getExpiresAt(),
                authorizationCode.getRevokedAt(),
                authorizationCode.isValid(now),
                authorizationCode.isExpired(now),
                authorizationCode.isRevoked(),
                authorizationCode.getCreatedAt(),
                authorizationCode.getUpdatedAt()
        );
    }
}
