package dromon.api.backend.modules.identity.dtos;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordReq(

        @NotBlank(message = "A senha atual é obrigatória.")
        @Size(max = 128)
        String currentPassword,

        @NotBlank(message = "A nova senha é obrigatória.")
        @Size(
                min = 12,
                max = 128,
                message = "A senha deve possuir entre 12 e 128 caracteres."
        )
        String newPassword

) {
    @Override
    public String toString() {
        return "ChangePasswordRequest[REDACTED]";
    }
}