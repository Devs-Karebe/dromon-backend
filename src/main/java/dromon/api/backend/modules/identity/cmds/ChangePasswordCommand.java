package dromon.api.backend.modules.identity.cmds;

public record ChangePasswordCommand(
        String currentPassword,
        String newPassword
) {
    @Override
    public String toString() {
        return "ChangePasswordCommand[REDACTED]";
    }
}