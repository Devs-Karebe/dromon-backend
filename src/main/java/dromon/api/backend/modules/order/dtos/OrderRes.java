package dromon.api.backend.modules.order.dtos;


import dromon.api.backend.modules.order.domain.Order;
import dromon.api.backend.modules.order.enums.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record OrderRes(
        UUID id,
        UUID requestedBy,
        UUID workLocationId,
        String workLocationName,
        UUID authorizationCodeId,
        LocalDate mealDate,
        MealType mealType,
        OrderStatus status,
        long mealCount,
        long pendingSpecialCount,
        Boolean outsideWindow,
        Long version,
        Instant submittedAt,
        UUID reviewedBy,
        Instant reviewedAt,
        String reviewReason,
        UUID forwardedBy,
        Instant forwardedAt,
        UUID forwardBatchId,
        List<OrderItemRes> items,
        Instant createdAt,
        Instant updatedAt
) {

    public static OrderRes from(Order order) {

        return new OrderRes(
                order.getId(),
                order.getRequestedBy(),
                order.getWorkLocationId(),
                order.getLocationNameSnapshot(),
                order.getAuthorizationCodeId(),
                order.getMealDate(),
                order.getMealType(),
                order.getStatus(),
                order.getMealCount(),
                order.getPendingSpecialCount(),
                order.getOutsideWindow(),
                order.getVersion(),
                order.getSubmittedAt(),
                order.getReviewedBy(),
                order.getReviewedAt(),
                order.getReviewReason(),
                order.getForwardedBy(),
                order.getForwardedAt(),
                order.getForwardBatchId(),
                order.getItems().stream()
                        .map(OrderItemRes::from)
                        .toList(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}