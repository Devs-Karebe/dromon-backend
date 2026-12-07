package dromon.api.backend.modules.employee.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateEmployeeReq(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 255)
        String name,

        @NotBlank(message = "O identificador externo é obrigatório.")
        @Size(max = 255)
        String externalId,

        @Size(max = 255)
        String jobTitle,

        @Size(max = 255)
        String department

) {
}