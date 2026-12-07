package dromon.api.backend.modules.employee.ucs;

import dromon.api.backend.modules.employee.cmds.ListEmployeesCommand;
import dromon.api.backend.modules.employee.dtos.EmployeeRes;
import org.springframework.data.domain.Page;

public interface UC_ListEmployee {

    Page<EmployeeRes> execute(ListEmployeesCommand command);
}