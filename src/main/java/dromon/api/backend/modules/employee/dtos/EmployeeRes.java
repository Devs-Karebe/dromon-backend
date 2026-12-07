package dromon.api.backend.modules.employee.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import dromon.api.backend.modules.employee.domain.Employee;

import java.time.Instant;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EmployeeRes(
        UUID id,
        String name,
        String externalId,
        String jobTitle,
        String department,
        Boolean active,
        Instant createdAt,
        Instant updatedAt
) {

    public static EmployeeRes from(Employee employee) {

        return new EmployeeRes(
                employee.getId(),
                employee.getName(),
                employee.getExternalId(),
                employee.getJobTitle(),
                employee.getDepartment(),
                employee.isActive(),
                employee.getCreatedAt(),
                employee.getUpdatedAt()
        );
    }

    public static EmployeeRes minimal(Employee employee) {

        return new EmployeeRes(
                employee.getId(),
                employee.getName(),
                null,
                null,
                null,
                null,
                null,
                null
        );
    }
}