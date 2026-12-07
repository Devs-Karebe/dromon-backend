package dromon.api.backend.modules.order.cmds;

import java.util.UUID;

public record OrderSelectionCommand(
        UUID id,
        long version
) {
}
