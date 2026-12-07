package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.modules.identity.service.SessionRevocationService;
import org.springframework.stereotype.Component;

@Component
class UC_LogoutImpl implements UC_Logout {

    private final SessionRevocationService sessionRevocationService;

    UC_LogoutImpl(
            SessionRevocationService sessionRevocationService
    ) {
        this.sessionRevocationService = sessionRevocationService;
    }

    @Override
    public void execute() {

        sessionRevocationService.revokeCurrentSession();
    }
}