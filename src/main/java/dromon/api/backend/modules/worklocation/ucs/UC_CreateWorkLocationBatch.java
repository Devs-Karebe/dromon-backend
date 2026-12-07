package dromon.api.backend.modules.worklocation.ucs;

import dromon.api.backend.modules.worklocation.cmds.CreateWorkLocationBatchCommand;
import dromon.api.backend.modules.worklocation.dtos.CreateWorkLocationBatchRes;

public interface UC_CreateWorkLocationBatch {

    CreateWorkLocationBatchRes execute(
            CreateWorkLocationBatchCommand command
    );
}