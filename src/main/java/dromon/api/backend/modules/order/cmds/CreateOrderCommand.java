package dromon.api.backend.modules.order.cmds;

import dromon.api.backend.modules.order.enums.MealType;

import java.time.LocalDate;
import java.util.List;

public record CreateOrderCommand(
        LocalDate mealDate,
        MealType mealType,
        String authorizationCode,
        String idempotencyKey,
        List<OrderItemCommand> items
) {
    @Override
    public String toString() {
        return "CreateOrderCommand[REDACTED]";
    }
}
