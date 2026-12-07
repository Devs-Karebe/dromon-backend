package dromon.api.backend.modules.order.dtos;

import dromon.api.backend.modules.order.domain.OrderItem;
import dromon.api.backend.modules.order.enums.*;

import java.time.Instant;
import java.util.UUID;

public record OrderItemRes(
        UUID id,
        UUID employeeId,
        String employeeName,
        MealKind requestedKind,
        MealKind effectiveKind,
        String preparation,
        SpecialStatus specialStatus,
        ItemStatus itemStatus,
        UUID reviewedBy,
        Instant reviewedAt,
        String reviewReason,
        UUID supersededByItemId
) {

    public static OrderItemRes from(OrderItem item) {

        return new OrderItemRes(
                item.getId(),
                item.getEmployeeId(),
                item.getEmployeeNameSnapshot(),
                item.getRequestedKind(),
                item.getEffectiveKind(),
                item.getPreparation(),
                item.getSpecialStatus(),
                item.getItemStatus(),
                item.getReviewedBy(),
                item.getReviewedAt(),
                item.getReviewReason(),
                item.getSupersededByItemId()
        );
    }
}