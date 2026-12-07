package dromon.api.backend.modules.employee.dtos;

import jakarta.validation.constraints.Size;

public record UpdateEmployeeReq(

        @Size(max = 255)
        String name,

        @Size(max = 255)
        String externalId,

        @Size(max = 255)
        String jobTitle,

        @Size(max = 255)
        String department,

        Boolean active

) {
}