package dromon.api.backend.modules.worklocation.cmds;

import java.util.List;

public record CreateWorkLocationBatchCommand(
        List<CreateWorkLocationCommand> workLocations
) {
}