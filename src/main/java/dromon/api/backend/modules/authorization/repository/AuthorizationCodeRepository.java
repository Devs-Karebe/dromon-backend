package dromon.api.backend.modules.authorization.repository;

import dromon.api.backend.modules.authorization.domain.AuthorizationCode;
import dromon.api.backend.modules.authorization.enums.PeriodKind;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AuthorizationCodeRepository
        extends JpaRepository<AuthorizationCode, UUID> {

    boolean existsByCodeMac(String codeMac);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AuthorizationCode> findByCodeMac(String codeMac);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a FROM AuthorizationCode a
        WHERE a.id = :id
        """)
    Optional<AuthorizationCode> findByIdForUpdate(
            @Param("id") UUID id
    );

    Page<AuthorizationCode> findAllByPeriodKind(
            PeriodKind periodKind,
            Pageable pageable
    );
}
