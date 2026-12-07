package dromon.api.backend.modules.order.ucs;

import dromon.api.backend.modules.order.cmds.ListOrdersCommand;
import dromon.api.backend.modules.order.dtos.OrderRes;
import org.springframework.data.domain.Page;

public interface UC_ListOrders {

    Page<OrderRes> execute(ListOrdersCommand command);
}
