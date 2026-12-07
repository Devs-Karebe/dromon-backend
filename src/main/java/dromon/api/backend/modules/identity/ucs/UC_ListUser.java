package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.modules.identity.cmds.ListUserCommand;
import dromon.api.backend.modules.identity.dtos.UserRes;
import org.springframework.data.domain.Page;

public interface UC_ListUser {
    Page<UserRes> execute(ListUserCommand command);
}