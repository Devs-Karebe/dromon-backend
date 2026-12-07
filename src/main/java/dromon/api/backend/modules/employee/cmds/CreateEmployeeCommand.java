package dromon.api.backend.modules.employee.cmds;

public record CreateEmployeeCommand(
        String name,
        String externalId,
        String jobTitle,
        String department
) {
}