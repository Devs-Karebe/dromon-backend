package dromon.api.backend.modules.order.ucs;


import dromon.api.backend.modules.order.cmds.CreateOrderCommand;
import dromon.api.backend.modules.order.dtos.OrderRes;

public interface UC_CreateOrder {

    OrderRes execute(CreateOrderCommand command);
}