package dromon.api.backend.modules.authorization.cmds;

import dromon.api.backend.modules.authorization.enums.PeriodKind;

public record GenerateAuthorizationCodeCommand(
        PeriodKind periodKind
) {
}