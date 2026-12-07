package dromon.api.backend.modules.order.cmds;

import dromon.api.backend.modules.order.enums.SpecialDecision;

import java.util.UUID;

public record ReviewOrderItemCommand(
        UUID orderId,
        UUID itemId,
        long version,
        SpecialDecision decision,
        String preparation,
        String reason
) {
}