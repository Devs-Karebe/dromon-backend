package dromon.api.backend.modules.identity.cmds;


public record ListUserCommand(
        int page,
        int size
) {
}