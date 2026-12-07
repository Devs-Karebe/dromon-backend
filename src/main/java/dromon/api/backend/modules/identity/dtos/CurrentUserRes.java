package dromon.api.backend.modules.identity.dtos;


import dromon.api.backend.modules.identity.enums.UserRole;

import java.util.UUID;

public record CurrentUserRes(
        UUID id,
        UUID employeeId,
        UUID workLocationId,
        String login,
        UserRole role,
        boolean mustChangePassword
) {
}