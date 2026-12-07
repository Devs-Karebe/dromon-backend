package dromon.api.backend.modules.employee.domain;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "employee")
@Getter
@EqualsAndHashCode(of = "id")
public class Employee {

    @Id
    @UuidGenerator
    @Column(nullable = false, updatable = false)
    @Setter
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "external_id", nullable = false, unique = true)
    private String externalId;

    @Column(name = "job_title", length = 255)
    private String jobTitle;

    @Column(name = "department", length = 255)
    private String department;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Employee() {
    }

    public Employee(String name, String externalId) {
        this(name, externalId, null, null);
    }

    public Employee(
            String name,
            String externalId,
            String jobTitle,
            String department
    ) {
        this.name = requireNonBlank(name, "Nome");
        this.externalId = requireNonBlank(
                externalId, "Identificador externo"
        );

        this.jobTitle = normalizeOptional(jobTitle);
        this.department = normalizeOptional(department);
        this.active = true;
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

    public void rename(String name) {
        this.name = requireNonBlank(name, "Nome");
    }

    public void changeExternalId(String externalId) {
        this.externalId = requireNonBlank(
                externalId, "Identificador externo"
        );
    }

    public void changeJobTitle(String jobTitle) {
        this.jobTitle = normalizeOptional(jobTitle);
    }

    public void changeDepartment(String department) {
        this.department = normalizeOptional(department);
    }

    public boolean complementMissingData(
            String jobTitle,
            String department
    ) {
        boolean changed = false;

        String normalizedJobTitle = normalizeOptional(jobTitle);
        String normalizedDepartment = normalizeOptional(department);

        if (normalizeOptional(this.jobTitle) == null
                && normalizedJobTitle != null) {
            this.jobTitle = normalizedJobTitle;
            changed = true;
        }

        if (normalizeOptional(this.department) == null
                && normalizedDepartment != null) {
            this.department = normalizedDepartment;
            changed = true;
        }

        return changed;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private static String requireNonBlank(
            String value,
            String field
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " é obrigatório."
            );
        }

        return value.strip();
    }

    private static String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.strip();
    }
}