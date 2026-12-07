package dromon.api.backend.modules.employee.dtos;


import java.util.List;

public record CreateEmployeeBatchRes(
        int total,
        int created,
        int updated,
        int unchanged,
        int rejected,
        List<RejectedItem> errors
) {

    public record RejectedItem(
            int row,
            String externalId,
            String reason
    ) {
    }
}