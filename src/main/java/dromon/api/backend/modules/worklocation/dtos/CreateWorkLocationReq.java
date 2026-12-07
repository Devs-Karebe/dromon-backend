package dromon.api.backend.modules.worklocation.dtos;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWorkLocationReq(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 255)
        String name

) {
}