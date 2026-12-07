package dromon.api.backend.modules.authorization.cmds;

import dromon.api.backend.modules.authorization.enums.PeriodKind;

public record ListAuthorizationCodeCommand(
        PeriodKind periodKind,
        int page,
        int size
) {
}
