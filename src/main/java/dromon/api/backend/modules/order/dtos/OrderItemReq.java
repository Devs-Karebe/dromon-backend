package dromon.api.backend.modules.order.dtos;


import dromon.api.backend.modules.order.enums.MealKind;

import jakarta.validation.constraints.*;

import java.util.UUID;

public record OrderItemReq(

        @NotNull
        UUID employeeId,

        @NotNull
        MealKind requestedKind,

        @Size(max = 255)
        String preparation

) {
}