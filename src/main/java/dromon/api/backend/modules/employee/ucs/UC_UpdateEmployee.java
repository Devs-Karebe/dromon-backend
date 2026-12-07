package dromon.api.backend.modules.employee.ucs;

import dromon.api.backend.modules.employee.cmds.UpdateEmployeeCommand;

public interface UC_UpdateEmployee {

    void execute(UpdateEmployeeCommand command);
}