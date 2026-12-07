package dromon.api.backend.modules.authorization.dtos;


import dromon.api.backend.modules.authorization.enums.PeriodKind;

import jakarta.validation.constraints.NotNull;

public record GenerateAuthorizationCodeReq(

        @NotNull(message = "O período é obrigatório.")
        PeriodKind periodKind

) {
}