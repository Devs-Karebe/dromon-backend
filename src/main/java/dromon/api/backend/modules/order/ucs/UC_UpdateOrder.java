package dromon.api.backend.modules.order.ucs;

import dromon.api.backend.modules.order.cmds.UpdateOrderCommand;
import dromon.api.backend.modules.order.dtos.OrderRes;

public interface UC_UpdateOrder {

    OrderRes execute(UpdateOrderCommand command);
}
