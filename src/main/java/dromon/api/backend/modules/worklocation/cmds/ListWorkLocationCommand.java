package dromon.api.backend.modules.worklocation.cmds;

public record ListWorkLocationCommand(
        String name,
        Boolean active,
        int page,
        int size
) {
}