package dromon.api.backend.modules.identity.dtos;


import java.util.UUID;

public record UpdateUserReq(
        UUID workLocationId,
        Boolean active
) {
}