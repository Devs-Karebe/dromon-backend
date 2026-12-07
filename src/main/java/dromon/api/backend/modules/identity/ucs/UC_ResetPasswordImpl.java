package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.core.exceptions.BusinessException;
import dromon.api.backend.core.exceptions.ResourceNotFoundException;
import dromon.api.backend.modules.identity.cmds.ResetPasswordCommand;
import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.identity.repository.UserRepository;
import dromon.api.backend.modules.identity.service.SessionRevocationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_ResetPasswordImpl implements UC_ResetPassword {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionRevocationService sessionRevocationService;

    UC_ResetPasswordImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            SessionRevocationService sessionRevocationService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionRevocationService = sessionRevocationService;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public void execute(ResetPasswordCommand command) {

        var user = userRepository
                .findById(command.userId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));

        if (user.getRole() != UserRole.SEGMENT_CLERK) {
            throw new AccessDeniedException(
                    "Somente senhas de apontadores podem ser redefinidas."
            );
        }

        if (!user.isActive()) {
            throw new BusinessException(
                    "Não é possível redefinir a senha de uma conta inativa."
            );
        }

        if (command.temporaryPassword() == null
                || command.temporaryPassword().isBlank()) {
            throw new BadRequestException(
                    "A senha temporária não pode estar vazia."
            );
        }

        if (passwordEncoder.matches(
                command.temporaryPassword(),
                user.getPasswordHash()
        )) {
            throw new BadRequestException(
                    "A senha temporária deve ser diferente da atual."
            );
        }

        String passwordHash = passwordEncoder.encode(
                command.temporaryPassword()
        );

        user.resetPassword(passwordHash);

        userRepository.save(user);

        sessionRevocationService.revokeAllAfterCommit(
                user.getId()
        );
    }
}