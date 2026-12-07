package dromon.api.backend.modules.identity.cmds;

import java.util.UUID;

public record CreateUserCommand(
        UUID employeeId,
        UUID workLocationId,
        String login,
        String temporaryPassword
) {
    @Override
    public String toString() {
        return "CreateUserCommand[REDACTED]";
    }
}