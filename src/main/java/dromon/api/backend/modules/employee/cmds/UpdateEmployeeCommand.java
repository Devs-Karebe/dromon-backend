package dromon.api.backend.modules.employee.cmds;

import java.util.UUID;

public record UpdateEmployeeCommand(
        UUID employeeId,
        String name,
        String externalId,
        String jobTitle,
        String department,
        Boolean active
) {
}