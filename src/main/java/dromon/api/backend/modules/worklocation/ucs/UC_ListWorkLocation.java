package dromon.api.backend.modules.worklocation.ucs;

import dromon.api.backend.modules.worklocation.cmds.ListWorkLocationCommand;
import dromon.api.backend.modules.worklocation.dtos.WorkLocationRes;
import org.springframework.data.domain.Page;

public interface UC_ListWorkLocation {

    Page<WorkLocationRes> execute(
            ListWorkLocationCommand command
    );
}
