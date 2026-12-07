package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.modules.identity.cmds.LoginCommand;
import dromon.api.backend.modules.identity.dtos.LoginUserRes;
import org.springframework.security.core.Authentication;

public interface UC_Login {
    LoginUserRes execute(LoginCommand command);
}