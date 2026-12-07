package dromon.api.backend.modules.authorization.ucs;

import dromon.api.backend.modules.authorization.repository.AuthorizationCodeRepository;
import dromon.api.backend.modules.authorization.security.AuthorizationCodeSecurity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Component
class UC_ValidateAuthorizationCodeImpl
        implements UC_ValidateAuthorizationCode {

    private final AuthorizationCodeRepository repository;
    private final AuthorizationCodeSecurity security;

    UC_ValidateAuthorizationCodeImpl(
            AuthorizationCodeRepository repository,
            AuthorizationCodeSecurity security
    ) {
        this.repository = repository;
        this.security = security;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    @PreAuthorize("hasRole('SEGMENT_CLERK')")
    public UUID execute(String code) {

        if (code == null || !code.matches("[0-9]{6}")) {
            throw invalidCode();
        }

        String codeMac = security.mac(code);

        var authorizationCode = repository
                .findByCodeMac(codeMac)
                .orElseThrow(this::invalidCode);

        if (!authorizationCode.isValid(Instant.now())) {
            throw invalidCode();
        }

        return authorizationCode.getId();
    }

    private IllegalArgumentException invalidCode() {
        return new IllegalArgumentException(
                "Código de autorização inválido."
        );
    }
}