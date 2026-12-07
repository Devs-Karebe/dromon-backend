package dromon.api.backend.modules.authorization.ucs;

import dromon.api.backend.modules.authorization.cmds.ListAuthorizationCodeCommand;
import dromon.api.backend.modules.authorization.dtos.AuthorizationCodeRes;
import org.springframework.data.domain.Page;

    public interface UC_ListAuthorizationCodes {

        Page<AuthorizationCodeRes> execute(
                ListAuthorizationCodeCommand command
        );
    }