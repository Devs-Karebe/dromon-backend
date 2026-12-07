package dromon.api.backend.modules.employee.cmds;

import java.util.List;

public record CreateEmployeeBatchCommand(
        List<EmployeeItem> employees
) {

    public record EmployeeItem(
            String name,
            String externalId,
            String jobTitle,
            String department,
            Boolean active
    ) {
    }
}