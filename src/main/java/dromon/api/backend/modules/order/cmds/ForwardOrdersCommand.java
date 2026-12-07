package dromon.api.backend.modules.order.cmds;

import java.util.List;

public record ForwardOrdersCommand(
        List<OrderSelectionCommand> orders,
        String idempotencyKey
) {
}
