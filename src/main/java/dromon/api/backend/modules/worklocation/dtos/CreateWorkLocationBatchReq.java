package dromon.api.backend.modules.worklocation.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateWorkLocationBatchReq(

        @NotEmpty
        @Size(max = 500)
        List<CreateWorkLocationReq> workLocations

) {
}
