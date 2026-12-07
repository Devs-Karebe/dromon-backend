package dromon.api.backend.modules.order.dtos;


import jakarta.validation.constraints.*;

public record RejectOrderReq(

        @NotBlank
        @Size(max = 255)
        String reason

) {
}