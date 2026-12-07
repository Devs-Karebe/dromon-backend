package dromon.api.backend.modules.employee.ucs;

import dromon.api.backend.modules.employee.cmds.CreateEmployeeCommand;
import dromon.api.backend.modules.employee.dtos.EmployeeRes;

public interface UC_CreateEmployee {

    EmployeeRes execute(CreateEmployeeCommand command);
}