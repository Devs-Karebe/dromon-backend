package dromon.api.backend.modules.order.dtos;


import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.UUID;

public record UpdateOrderReq(

        UUID workLocationId,

        List<@NotNull UUID> removeItemIds,

        List<@NotNull @Valid OrderItemReq> addItems,

        @NotBlank
        @Size(max = 255)
        String reason

) {
}