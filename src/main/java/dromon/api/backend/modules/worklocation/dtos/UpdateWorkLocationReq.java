package dromon.api.backend.modules.worklocation.dtos;

import jakarta.validation.constraints.Size;

public record UpdateWorkLocationReq(

        @Size(max = 255)
        String name,

        Boolean active

) {
}