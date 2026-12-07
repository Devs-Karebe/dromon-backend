package dromon.api.backend.modules.order.dtos;

import dromon.api.backend.modules.order.domain.Order;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ForwardOrdersRes(
        UUID forwardBatchId,
        Instant forwardedAt,
        long orderCount,
        long mealCount
) {

    public static ForwardOrdersRes from(
            UUID batchId,
            List<Order> orders
    ) {

        return new ForwardOrdersRes(
                batchId,
                orders.stream()
                        .map(Order::getForwardedAt)
                        .max(Instant::compareTo)
                        .orElseThrow(),
                orders.size(),
                orders.stream()
                        .mapToLong(Order::getMealCount)
                        .sum()
        );
    }
}