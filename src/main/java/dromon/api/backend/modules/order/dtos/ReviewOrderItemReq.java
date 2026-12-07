package dromon.api.backend.modules.order.dtos;


import dromon.api.backend.modules.order.enums.SpecialDecision;

import jakarta.validation.constraints.*;

public record ReviewOrderItemReq(

        @NotNull
        SpecialDecision decision,

        @Size(max = 255)
        String preparation,

        @Size(max = 255)
        String reason

) {
}