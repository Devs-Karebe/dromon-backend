package dromon.api.backend.modules.authorization.ucs;


import dromon.api.backend.modules.authorization.cmds.GenerateAuthorizationCodeCommand;
import dromon.api.backend.modules.authorization.dtos.GeneratedAuthorizationCodeRes;

public interface UC_GenerateAuthorizationCode {

    GeneratedAuthorizationCodeRes execute(
            GenerateAuthorizationCodeCommand command
    );
}