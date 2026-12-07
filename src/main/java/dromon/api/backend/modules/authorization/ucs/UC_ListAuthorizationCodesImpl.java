package dromon.api.backend.modules.authorization.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.modules.authorization.cmds.ListAuthorizationCodeCommand;
import dromon.api.backend.modules.authorization.domain.AuthorizationCode;
import dromon.api.backend.modules.authorization.dtos.AuthorizationCodeRes;
import dromon.api.backend.modules.authorization.repository.AuthorizationCodeRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
class UC_ListAuthorizationCodesImpl
        implements UC_ListAuthorizationCodes {

    private final AuthorizationCodeRepository repository;

    UC_ListAuthorizationCodesImpl(
            AuthorizationCodeRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public Page<AuthorizationCodeRes> execute(
            ListAuthorizationCodeCommand command
    ) {

        if (command.page() < 0
                || command.size() < 1
                || command.size() > 100) {

            throw new BadRequestException(
                    "Parâmetros de paginação inválidos."
            );
        }

        var pageable = PageRequest.of(
                command.page(),
                command.size(),
                Sort.by("createdAt").descending()
                        .and(Sort.by("id").ascending())
        );

        Page<AuthorizationCode> codes =
                command.periodKind() == null
                        ? repository.findAll(pageable)
                        : repository.findAllByPeriodKind(
                        command.periodKind(),
                        pageable
                );

        Instant now = Instant.now();

        return codes.map(code ->
                AuthorizationCodeRes.from(code, now)
        );
    }
}