package dromon.api.backend.modules.worklocation.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import dromon.api.backend.modules.worklocation.domain.WorkLocation;

import java.time.Instant;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record WorkLocationRes(
        UUID id,
        String name,
        Boolean active,
        Instant createdAt,
        Instant updatedAt
) {

    public static WorkLocationRes from(
            WorkLocation workLocation
    ) {
        return new WorkLocationRes(
                workLocation.getId(),
                workLocation.getName(),
                workLocation.isActive(),
                workLocation.getCreatedAt(),
                workLocation.getUpdatedAt()
        );
    }

    public static WorkLocationRes minimal(
            WorkLocation workLocation
    ) {
        return new WorkLocationRes(
                workLocation.getId(),
                workLocation.getName(),
                null,
                null,
                null
        );
    }
}