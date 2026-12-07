package dromon.api.backend.modules.employee.ucs;

import dromon.api.backend.modules.employee.cmds.CreateEmployeeBatchCommand;
import dromon.api.backend.modules.employee.dtos.CreateEmployeeBatchRes;

public interface UC_CreateEmployeeBatch {

    CreateEmployeeBatchRes execute(
            CreateEmployeeBatchCommand command
    );
}