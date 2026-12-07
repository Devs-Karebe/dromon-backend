package dromon.api.backend.modules.identity.ucs;


import dromon.api.backend.modules.identity.cmds.ChangePasswordCommand;

public interface UC_ChangePassword {

    void execute(ChangePasswordCommand command);
}