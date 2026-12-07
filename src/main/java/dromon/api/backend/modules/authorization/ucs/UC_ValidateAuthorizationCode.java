package dromon.api.backend.modules.authorization.ucs;

import java.util.UUID;

public interface UC_ValidateAuthorizationCode {

    UUID execute(String code);
}
