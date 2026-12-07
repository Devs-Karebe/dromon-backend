package dromon.api.backend.modules.order.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record ForwardOrdersReq(

        @NotEmpty
        List<@NotNull @Valid OrderSelectionReq> orders

) {
}
