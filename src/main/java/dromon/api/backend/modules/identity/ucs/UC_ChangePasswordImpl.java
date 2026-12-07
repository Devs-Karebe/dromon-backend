package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.modules.identity.cmds.ChangePasswordCommand;
import dromon.api.backend.modules.identity.repository.UserRepository;
import dromon.api.backend.modules.identity.service.SessionRevocationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_ChangePasswordImpl implements UC_ChangePassword {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionRevocationService sessionRevocationService;

    UC_ChangePasswordImpl(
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
    @PreAuthorize("isAuthenticated()")
    public void execute(ChangePasswordCommand command) {

        String login = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        var user = userRepository
                .findByLogin(login)
                .orElseThrow(() -> new AccessDeniedException(
                        "Usuário indisponível."
                ));

        if (!user.isActive()) {
            throw new AccessDeniedException(
                    "Conta está inativa."
            );
        }

        if (!passwordEncoder.matches(
                command.currentPassword(),
                user.getPasswordHash()
        )) {
            throw new BadCredentialsException(
                    "Senha atual incorreta."
            );
        }

        if (command.newPassword() == null
                || command.newPassword().isBlank()) {
            throw new BadRequestException(
                    "A nova senha não pode estar vazia."
            );
        }

        if (passwordEncoder.matches(
                command.newPassword(),
                user.getPasswordHash()
        )) {
            throw new BadRequestException(
                    "A nova senha deve ser diferente da atual."
            );
        }

        String passwordHash = passwordEncoder.encode(
                command.newPassword()
        );

        user.changePassword(passwordHash);

        userRepository.save(user);

        sessionRevocationService.revokeAllAfterCommit(
                user.getId()
        );
    }
}