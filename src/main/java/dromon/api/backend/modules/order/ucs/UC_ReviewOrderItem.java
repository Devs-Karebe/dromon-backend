package dromon.api.backend.modules.order.ucs;


import dromon.api.backend.modules.order.cmds.ReviewOrderItemCommand;
import dromon.api.backend.modules.order.dtos.OrderRes;

public interface UC_ReviewOrderItem {

    OrderRes execute(ReviewOrderItemCommand command);
}
