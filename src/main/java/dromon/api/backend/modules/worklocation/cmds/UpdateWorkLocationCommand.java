package dromon.api.backend.modules.worklocation.cmds;

import java.util.UUID;

public record UpdateWorkLocationCommand(
        UUID workLocationId,
        String name,
        Boolean active
) {
}