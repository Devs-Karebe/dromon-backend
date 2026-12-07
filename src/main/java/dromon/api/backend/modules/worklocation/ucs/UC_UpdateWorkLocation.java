package dromon.api.backend.modules.worklocation.ucs;

import dromon.api.backend.modules.worklocation.cmds.UpdateWorkLocationCommand;

public interface UC_UpdateWorkLocation {

    void execute(UpdateWorkLocationCommand command);
}