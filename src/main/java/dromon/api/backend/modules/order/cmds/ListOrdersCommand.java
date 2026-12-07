package dromon.api.backend.modules.order.cmds;


import dromon.api.backend.modules.order.enums.*;

import java.time.LocalDate;
import java.util.UUID;

public record ListOrdersCommand(
        LocalDate from,
        LocalDate to,
        UUID workLocationId,
        MealType mealType,
        OrderStatus status,
        int page,
        int size
) {
}
