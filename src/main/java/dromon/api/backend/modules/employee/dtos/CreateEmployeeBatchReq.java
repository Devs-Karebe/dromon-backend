package dromon.api.backend.modules.employee.dtos;


import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateEmployeeBatchReq(

        @NotEmpty
        @Size(max = 500)
        List<EmployeeItem> employees

) {

    public record EmployeeItem(
            String name,
            String externalId,
            String jobTitle,
            String department,
            Boolean active
    ) {
    }
}