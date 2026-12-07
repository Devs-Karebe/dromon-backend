package dromon.api.backend.modules.authorization.service;

import dromon.api.backend.modules.authorization.cmds.GenerateAuthorizationCodeCommand;
import dromon.api.backend.modules.authorization.cmds.ListAuthorizationCodeCommand;
import dromon.api.backend.modules.authorization.dtos.AuthorizationCodeRes;
import dromon.api.backend.modules.authorization.dtos.GenerateAuthorizationCodeReq;
import dromon.api.backend.modules.authorization.dtos.GeneratedAuthorizationCodeRes;
import dromon.api.backend.modules.authorization.enums.PeriodKind;

import dromon.api.backend.modules.authorization.ucs.UC_GenerateAuthorizationCode;
import dromon.api.backend.modules.authorization.ucs.UC_ListAuthorizationCodes;
import dromon.api.backend.modules.authorization.ucs.UC_RevokeAuthorizationCode;
import dromon.api.backend.modules.authorization.ucs.UC_ValidateAuthorizationCode;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthorizationCodeService {

    private final UC_GenerateAuthorizationCode generateCode;
    private final UC_ListAuthorizationCodes listCodes;
    private final UC_RevokeAuthorizationCode revokeCode;
    private final UC_ValidateAuthorizationCode validateCode;

    public AuthorizationCodeService(
            UC_GenerateAuthorizationCode generateCode,
            UC_ListAuthorizationCodes listCodes,
            UC_RevokeAuthorizationCode revokeCode,
            UC_ValidateAuthorizationCode validateCode
    ) {
        this.generateCode = generateCode;
        this.listCodes = listCodes;
        this.revokeCode = revokeCode;
        this.validateCode = validateCode;
    }

    public GeneratedAuthorizationCodeRes generate(
            GenerateAuthorizationCodeReq request
    ) {
        return generateCode.execute(
                new GenerateAuthorizationCodeCommand(
                        request.periodKind()
                )
        );
    }

    public Page<AuthorizationCodeRes> list(
            PeriodKind periodKind,
            int page,
            int size
    ) {
        return listCodes.execute(
                new ListAuthorizationCodeCommand(
                        periodKind,
                        page,
                        size
                )
        );
    }

    public void revoke(UUID authorizationCodeId) {
        revokeCode.execute(authorizationCodeId);
    }

    public UUID validate(String code) {
        return validateCode.execute(code);
    }
}
