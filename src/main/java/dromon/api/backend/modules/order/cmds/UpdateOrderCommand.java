package dromon.api.backend.modules.order.cmds;

import java.util.List;
import java.util.UUID;

public record UpdateOrderCommand(
        UUID orderId,
        long version,
        UUID workLocationId,
        List<UUID> removeItemIds,
        List<OrderItemCommand> addItems,
        String reason
) {
}
