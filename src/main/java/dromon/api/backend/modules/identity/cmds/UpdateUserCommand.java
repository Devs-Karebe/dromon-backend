package dromon.api.backend.modules.identity.cmds;

import java.util.UUID;

public record UpdateUserCommand(
        UUID userId,
        UUID workLocationId,
        Boolean active
) {
}