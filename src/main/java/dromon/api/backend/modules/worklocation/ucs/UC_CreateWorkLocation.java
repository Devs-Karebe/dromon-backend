package dromon.api.backend.modules.worklocation.ucs;

import dromon.api.backend.modules.worklocation.cmds.CreateWorkLocationCommand;
import dromon.api.backend.modules.worklocation.dtos.WorkLocationRes;

public interface UC_CreateWorkLocation {

    WorkLocationRes execute(
            CreateWorkLocationCommand command
    );
}