package dromon.api.backend.modules.worklocation.domain;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "work_location"
)
@Getter
@EqualsAndHashCode(of = "id")
public class WorkLocation {

    @Id
    @UuidGenerator
    @Column(nullable = false, updatable = false)
    @Setter
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected WorkLocation() {
    }

    public WorkLocation(String name) {
        this.name = requireNonBlank(name);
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
        this.name = requireNonBlank(name);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private static String requireNonBlank(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do local é obrigatório."
            );
        }

        return value.strip();
    }
}