package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.modules.identity.cmds.UpdateUserCommand;

public interface UC_UpdateUser {
    void execute(UpdateUserCommand command);
}