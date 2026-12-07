package dromon.api.backend.modules.authorization.ucs;

import dromon.api.backend.core.exceptions.ResourceNotFoundException;
import dromon.api.backend.modules.authorization.repository.AuthorizationCodeRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
class UC_RevokeAuthorizationCodeImpl
        implements UC_RevokeAuthorizationCode {

    private final AuthorizationCodeRepository repository;

    UC_RevokeAuthorizationCodeImpl(
            AuthorizationCodeRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public void execute(UUID authorizationCodeId) {

        var authorizationCode = repository
                .findByIdForUpdate(authorizationCodeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Código de autorização não encontrado."
                ));

        authorizationCode.revoke();

        repository.save(authorizationCode);
    }
}