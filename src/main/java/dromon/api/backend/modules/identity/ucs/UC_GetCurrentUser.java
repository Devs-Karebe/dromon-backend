package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.modules.identity.dtos.CurrentUserRes;

public interface UC_GetCurrentUser {
    CurrentUserRes execute();
}