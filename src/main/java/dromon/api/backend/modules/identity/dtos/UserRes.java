package dromon.api.backend.modules.identity.dtos;

import dromon.api.backend.modules.identity.enums.UserRole;

import java.time.Instant;
import java.util.UUID;

public record UserRes(
        UUID id,
        UUID employeeId,
        UUID workLocationId,
        String login,
        UserRole role,
        boolean active,
        boolean mustChangePassword,
        Instant createdAt,
        Instant updatedAt
) {
}