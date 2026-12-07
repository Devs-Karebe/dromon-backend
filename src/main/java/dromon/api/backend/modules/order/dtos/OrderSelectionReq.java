package dromon.api.backend.modules.order.dtos;

import jakarta.validation.constraints.*;

import java.util.UUID;

public record OrderSelectionReq(

        @NotNull
        UUID id,

        @NotNull
        @PositiveOrZero
        Long version

) {
}