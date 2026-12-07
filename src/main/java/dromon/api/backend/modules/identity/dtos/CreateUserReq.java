package dromon.api.backend.modules.identity.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateUserReq(

        @NotNull(message = "O funcionário é obrigatório.")
        UUID employeeId,

        @NotNull(message = "O local de trabalho é obrigatório.")
        UUID workLocationId,

        @NotBlank(message = "O login é obrigatório.")
        @Size(min = 3, max = 50,
                message = "O login deve possuir entre 3 e 50 caracteres.")
        String login

) {
}