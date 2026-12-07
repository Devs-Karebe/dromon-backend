package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.modules.identity.cmds.ResetPasswordCommand;

public interface UC_ResetPassword{

    void execute(ResetPasswordCommand command);
}

