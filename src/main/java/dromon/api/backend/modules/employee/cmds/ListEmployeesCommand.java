package dromon.api.backend.modules.employee.cmds;


public record ListEmployeesCommand(
        String name,
        Boolean active,
        int page,
        int size
) {
}