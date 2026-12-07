package dromon.api.backend.modules.order.ucs;

import dromon.api.backend.modules.order.cmds.ForwardOrdersCommand;
import dromon.api.backend.modules.order.dtos.ForwardOrdersRes;

public interface UC_ForwardOrder {

    ForwardOrdersRes execute(ForwardOrdersCommand command);
}