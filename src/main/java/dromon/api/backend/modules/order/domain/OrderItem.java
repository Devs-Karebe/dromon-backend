package dromon.api.backend.modules.order.domain;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.core.exceptions.ConflictException;
import dromon.api.backend.modules.order.enums.*;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "order_item",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"order_id", "employee_id"}
        )
)
@Getter
@EqualsAndHashCode(of = "id")
public class OrderItem {

    @Id
    @UuidGenerator
    @Column(nullable = false, updatable = false)
    @Setter
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "employee_name_snapshot", nullable = false)
    private String employeeNameSnapshot;

    @Enumerated(EnumType.STRING)
    @Column(name = "requested_kind", nullable = false)
    private MealKind requestedKind;

    @Enumerated(EnumType.STRING)
    @Column(name = "effective_kind")
    private MealKind effectiveKind;

    @Column(length = 255)
    private String preparation;

    @Enumerated(EnumType.STRING)
    @Column(name = "special_status", nullable = false)
    private SpecialStatus specialStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_status", nullable = false)
    private ItemStatus itemStatus;

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "review_reason")
    private String reviewReason;

    @Column(name = "superseded_by_item_id")
    private UUID supersededByItemId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected OrderItem() {
    }

    OrderItem(
            Order order,
            UUID employeeId,
            String employeeName,
            MealKind kind,
            String preparation
    ) {
        this.order = Objects.requireNonNull(order);
        this.employeeId = Objects.requireNonNull(employeeId);
        this.employeeNameSnapshot = Objects.requireNonNull(employeeName);
        this.requestedKind = Objects.requireNonNull(kind);
        this.preparation = preparation;
        this.itemStatus = ItemStatus.ACTIVE;

        if (kind == MealKind.STANDARD) {
            this.effectiveKind = MealKind.STANDARD;
            this.specialStatus = SpecialStatus.NOT_REQUESTED;
        } else {
            this.effectiveKind = null;
            this.specialStatus = SpecialStatus.PENDING;
        }
    }

    @PrePersist
    private void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void approveSpecial(
            UUID userId,
            String preparation
    ) {
        requirePendingSpecial();

        this.specialStatus = SpecialStatus.APPROVED;
        this.effectiveKind = MealKind.SPECIAL;

        if (preparation != null) {
            this.preparation = preparation;
        }

        this.reviewedBy = userId;
        this.reviewedAt = Instant.now();
    }

    public void rejectSpecial(UUID userId, String reason) {
        requirePendingSpecial();

        if (reason == null || reason.isBlank()) {
            throw new BadRequestException(
                    "Informe o motivo da recusa."
            );
        }

        this.specialStatus = SpecialStatus.REJECTED;
        this.effectiveKind = null;
        this.itemStatus = ItemStatus.CANCELLED;
        this.reviewedBy = userId;
        this.reviewedAt = Instant.now();
        this.reviewReason = reason;
    }

    public void cancel(UUID userId, String reason) {
        order.requireEditable();
        requireActive();

        this.itemStatus = ItemStatus.CANCELLED;
        this.effectiveKind = null;
        this.reviewedBy = userId;
        this.reviewedAt = Instant.now();
        this.reviewReason = reason;
    }

    public void supersede(UUID replacementItemId) {
        order.requireEditable();
        requireActive();

        this.itemStatus = ItemStatus.SUPERSEDED;
        this.supersededByItemId = Objects.requireNonNull(
                replacementItemId
        );
    }

    private void requireActive() {
        if (itemStatus != ItemStatus.ACTIVE) {
            throw new ConflictException("Item inativo.");
        }
    }

    private void requirePendingSpecial() {
        order.requireEditable();
        requireActive();

        if (specialStatus != SpecialStatus.PENDING) {
            throw new ConflictException(
                    "Item sem revisão especial pendente."
            );
        }
    }

    public boolean isEffective() {
        return itemStatus == ItemStatus.ACTIVE
                && effectiveKind != null;
    }

}