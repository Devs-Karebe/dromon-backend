package dromon.api.backend.modules.order.cmds;

import dromon.api.backend.modules.order.enums.MealKind;

import java.util.UUID;

public record OrderItemCommand(
        UUID employeeId,
        MealKind requestedKind,
        String preparation
) {
}
