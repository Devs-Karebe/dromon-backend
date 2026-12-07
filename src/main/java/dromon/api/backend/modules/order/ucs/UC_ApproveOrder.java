package dromon.api.backend.modules.order.ucs;


import dromon.api.backend.modules.order.dtos.OrderRes;

import java.util.UUID;

public interface UC_ApproveOrder {

    OrderRes execute(UUID orderId, long version);
}