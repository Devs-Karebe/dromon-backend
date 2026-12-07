package dromon.api.backend.modules.worklocation.dtos;


import java.util.List;

public record CreateWorkLocationBatchRes(

        int total,
        int created,
        int unchanged,
        int rejected,
        List<RejectedItem> errors

) {

    public record RejectedItem(
            int row,
            String name,
            String reason
    ) {
    }
}