package dromon.api.backend.modules.order.dtos;


import dromon.api.backend.modules.order.enums.MealType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record CreateOrderReq(

        @NotNull
        LocalDate mealDate,

        @NotNull
        MealType mealType,

        @NotBlank
        @Pattern(regexp = "[0-9]{6}")
        String authorizationCode,

        @NotEmpty
        List<@NotNull @Valid OrderItemReq> items

) {
    @Override
    public String toString() {
        return "CreateOrderRequest[REDACTED]";
    }
}