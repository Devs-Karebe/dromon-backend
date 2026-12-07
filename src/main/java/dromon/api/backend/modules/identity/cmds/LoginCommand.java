package dromon.api.backend.modules.identity.cmds;

public record LoginCommand(
        String login,
        String password
) {
    @Override
    public String toString() {
        return "LoginCommand[REDACTED]";
    }
}