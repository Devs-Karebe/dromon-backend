package dromon.api.backend.modules.authorization.domain;

import dromon.api.backend.modules.authorization.enums.PeriodKind;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "authorization_code")
@Getter
@EqualsAndHashCode(of = "id")
public class AuthorizationCode {

    @Id
    @UuidGenerator
    @Column(nullable = false, updatable = false)
    @Setter
    private UUID id;

    @Column(name = "issued_by", nullable = false, updatable = false)
    private UUID issuedBy;

    @Column(name = "code_mac", nullable = false,
            unique = true, updatable = false, length = 64)
    private String codeMac;

    @Enumerated(EnumType.STRING)
    @Column(name = "period_kind", nullable = false, updatable = false)
    private PeriodKind periodKind;

    @Column(name = "valid_from", nullable = false, updatable = false)
    private Instant validFrom;

    @Column(name = "expires_at", nullable = false, updatable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected AuthorizationCode() {
    }

    public AuthorizationCode(
            UUID issuedBy,
            String codeMac,
            PeriodKind periodKind,
            Instant validFrom
    ) {
        this.issuedBy = Objects.requireNonNull(issuedBy);
        this.codeMac = Objects.requireNonNull(codeMac);
        this.periodKind = Objects.requireNonNull(periodKind);
        this.validFrom = Objects.requireNonNull(validFrom);

        this.expiresAt = validFrom.plus(
                periodKind.getDuration()
        );
    }

    @PrePersist
    private void onCreate() {
        Instant now = Instant.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void revoke() {
        if (this.revokedAt == null) {
            this.revokedAt = Instant.now();
        }
    }

    public boolean isValid(Instant now) {
        return revokedAt == null
                && !now.isBefore(validFrom)
                && now.isBefore(expiresAt);
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

}