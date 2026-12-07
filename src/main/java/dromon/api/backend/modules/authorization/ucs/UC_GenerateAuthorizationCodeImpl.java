package dromon.api.backend.modules.authorization.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.modules.authorization.cmds.GenerateAuthorizationCodeCommand;
import dromon.api.backend.modules.authorization.domain.AuthorizationCode;
import dromon.api.backend.modules.authorization.dtos.GeneratedAuthorizationCodeRes;
import dromon.api.backend.modules.authorization.repository.AuthorizationCodeRepository;
import dromon.api.backend.modules.authorization.security.AuthorizationCodeSecurity;
import dromon.api.backend.modules.identity.repository.UserRepository;
import dromon.api.backend.modules.identity.enums.UserRole;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
class UC_GenerateAuthorizationCodeImpl
        implements UC_GenerateAuthorizationCode {

    private final AuthorizationCodeRepository repository;
    private final AuthorizationCodeSecurity security;
    private final UserRepository userRepository;

    UC_GenerateAuthorizationCodeImpl(
            AuthorizationCodeRepository repository,
            AuthorizationCodeSecurity security,
            UserRepository userRepository
    ) {
        this.repository = repository;
        this.security = security;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public GeneratedAuthorizationCodeRes execute(
            GenerateAuthorizationCodeCommand command
    ) {

        String login = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        var user = userRepository.findByLogin(login)
                .orElseThrow(() -> new AccessDeniedException(
                        "Usuário não encontrado."
                ));

        if (!user.isActive()
                || user.getRole() != UserRole.MEAL_LEADER) {
            throw new AccessDeniedException(
                    "Usuário não autorizado."
            );
        }

        if (command.periodKind() == null) {
            throw new BadRequestException(
                    "O período de validade é obrigatório."
            );
        }

        for (int attempt = 0; attempt < 10; attempt++) {

            String code = security.generate();
            String codeMac = security.mac(code);

            if (repository.existsByCodeMac(codeMac)) {
                continue;
            }

            AuthorizationCode authorizationCode =
                    new AuthorizationCode(
                            user.getId(),
                            codeMac,
                            command.periodKind(),
                            Instant.now()
                    );

            repository.saveAndFlush(authorizationCode);

            return new GeneratedAuthorizationCodeRes(
                    authorizationCode.getId(),
                    code,
                    authorizationCode.getPeriodKind(),
                    authorizationCode.getValidFrom(),
                    authorizationCode.getExpiresAt()
            );
        }

        throw new IllegalStateException(
                "Não foi possível gerar um código disponível."
        );
    }
}
