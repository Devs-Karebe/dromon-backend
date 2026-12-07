package dromon.api.backend.modules.identity.domain;

import dromon.api.backend.modules.identity.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "app_user"
)
@Getter
@EqualsAndHashCode(of = "id")
public class User {
    @Id
    @UuidGenerator
    @Column(nullable = false, updatable = false)
    @Setter
    private UUID id;

    @Column(name = "employee_id", unique = true)
    private UUID employeeId;

    @Column(name = "work_location_id")
    private UUID workLocationId;

    @Column(nullable = false, unique = true)
    private String login;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected User() {
    }

    public User(
            UUID employeeId,
            UUID workLocationId,
            String login,
            String passwordHash,
            UserRole role
    ) {
        this.role = Objects.requireNonNull(
                role, "Role must not be null"
        );

        if (role == UserRole.SEGMENT_CLERK) {
            Objects.requireNonNull(
                    employeeId,
                    "Segment clerk must have an employee"
            );

            Objects.requireNonNull(
                    workLocationId,
                    "Segment clerk must have a work location"
            );
        }

        this.employeeId = employeeId;
        this.workLocationId = workLocationId;
        this.login = requireNonBlank(login, "Login");
        this.passwordHash = requireNonBlank(
                passwordHash, "Password hash"
        );

        this.active = true;
        this.mustChangePassword = true;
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

    // Domain behaviors

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = requireNonBlank(
                passwordHash, "Password hash"
        );

        this.mustChangePassword = false;
    }

    public void resetPassword(String passwordHash) {
        this.passwordHash = requireNonBlank(
                passwordHash, "Password hash"
        );

        this.mustChangePassword = true;
    }

    public void changeWorkLocation(UUID workLocationId) {
        if (this.role != UserRole.SEGMENT_CLERK) {
            throw new IllegalStateException(
                    "Only segment clerks can change work location"
            );
        }

        this.workLocationId = Objects.requireNonNull(
                workLocationId,
                "Work location must not be null"
        );
    }

    // Internal validations

    private static String requireNonBlank(
            String value,
            String field
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " must not be blank"
            );
        }

        return value;
    }

    // Getters

    public UUID getId() {
        return id;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public UUID getWorkLocationId() {
        return workLocationId;
    }

    public String getLogin() {
        return login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
