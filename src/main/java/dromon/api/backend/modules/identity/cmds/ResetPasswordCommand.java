package dromon.api.backend.modules.identity.cmds;

import java.util.UUID;

public record ResetPasswordCommand(
        UUID userId,
        String temporaryPassword
) {
    @Override
    public String toString() {
        return "ResetPasswordCommand[REDACTED]";
    }
}