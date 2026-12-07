package dromon.api.backend.modules.identity.dtos;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginUserReq(

        @NotBlank(message = "O login é obrigatório.")
        @Size(max = 50)
        String login,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(max = 128)
        String password

) {
    @Override
    public String toString() {
        return "LoginRequest[REDACTED]";
    }
}