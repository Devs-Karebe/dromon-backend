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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity(name = "MealOrder")
@Table(
        name = "orders",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"requested_by", "idempotency_key"}
        )
)
@Getter
@EqualsAndHashCode(of = "id")
public class Order {

    @Id
    @UuidGenerator
    @Column(nullable = false, updatable = false)
    @Setter
    private UUID id;

    @Column(name = "requested_by", nullable = false)
    private UUID requestedBy;

    @Column(name = "work_location_id", nullable = false)
    private UUID workLocationId;

    @Column(name = "authorization_code_id", nullable = false)
    private UUID authorizationCodeId;

    @Column(name = "meal_date", nullable = false)
    private LocalDate mealDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false)
    private MealType mealType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    @Column(name = "outside_window")
    private Boolean outsideWindow;

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "review_reason")
    private String reviewReason;

    @Column(name = "forwarded_by")
    private UUID forwardedBy;

    @Column(name = "forwarded_at")
    private Instant forwardedAt;

    @Column(name = "forward_batch_id")
    private UUID forwardBatchId;

    @Column(name = "location_name_snapshot", nullable = false)
    private String locationNameSnapshot;

    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "request_fingerprint", nullable = false, length = 64)
    private String requestFingerprint;

    @Version
    private Long version;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL
    )
    private List<OrderItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Order() {
    }

    public Order(
            UUID requestedBy,
            UUID workLocationId,
            UUID authorizationCodeId,
            LocalDate mealDate,
            MealType mealType,
            String locationNameSnapshot,
            String idempotencyKey,
            String requestFingerprint
    ) {
        this.requestedBy = requestedBy;
        this.workLocationId = workLocationId;
        this.authorizationCodeId = authorizationCodeId;
        this.mealDate = mealDate;
        this.mealType = mealType;
        this.locationNameSnapshot = locationNameSnapshot;
        this.idempotencyKey = idempotencyKey;
        this.requestFingerprint = requestFingerprint;
        this.status = OrderStatus.SUBMITTED;
        this.submittedAt = Instant.now();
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

    public void addItem(
            UUID employeeId,
            String employeeName,
            MealKind kind,
            String preparation
    ) {
        requireEditable();

        boolean exists = items.stream()
                .anyMatch(item ->
                        item.getEmployeeId().equals(employeeId));

        if (exists) {
            throw new ConflictException(
                    "Funcionário já registrado neste pedido."
            );
        }

        items.add(new OrderItem(
                this,
                employeeId,
                employeeName,
                kind,
                preparation
        ));

        touch();
    }

    public void changeLocation(
            UUID locationId,
            String locationName
    ) {
        requireEditable();

        this.workLocationId = locationId;
        this.locationNameSnapshot = locationName;

        touch();
    }

    public void registerAdjustment(UUID userId, String reason) {
        requireEditable();

        this.status = OrderStatus.SUBMITTED;
        this.reviewedBy = userId;
        this.reviewedAt = Instant.now();
        this.reviewReason = reason;

        touch();
    }

    public void approve(UUID userId) {
        if (status != OrderStatus.SUBMITTED) {
            throw new ConflictException(
                    "Pedido indisponível para aprovação."
            );
        }

        if (getMealCount() == 0 || getPendingSpecialCount() > 0) {
            throw new ConflictException(
                    "Pedido vazio ou com especiais pendentes."
            );
        }

        this.status = OrderStatus.APPROVED;
        this.reviewedBy = userId;
        this.reviewedAt = Instant.now();
        this.reviewReason = null;

        touch();
    }

    public void reject(UUID userId, String reason) {
        requireEditable();

        if (reason == null || reason.isBlank()) {
            throw new BadRequestException(
                    "O motivo da recusa é obrigatório."
            );
        }

        this.status = OrderStatus.REJECTED;
        this.reviewedBy = userId;
        this.reviewedAt = Instant.now();
        this.reviewReason = reason;

        touch();
    }

    public void forward(UUID userId, UUID batchId) {
        if (status != OrderStatus.APPROVED) {
            throw new ConflictException(
                    "Somente pedidos aprovados podem ser encaminhados."
            );
        }

        this.status = OrderStatus.FORWARDED;
        this.forwardedBy = userId;
        this.forwardedAt = Instant.now();
        this.forwardBatchId = batchId;

        touch();
    }

    public void requireEditable() {
        if (status != OrderStatus.SUBMITTED
                && status != OrderStatus.APPROVED) {

            throw new ConflictException(
                    "Pedido não pode ser alterado."
            );
        }
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    public long getMealCount() {
        return items.stream()
                .filter(OrderItem::isEffective)
                .count();
    }

    public long getPendingSpecialCount() {
        return items.stream()
                .filter(item -> item.getItemStatus() == ItemStatus.ACTIVE)
                .filter(item -> item.getSpecialStatus() == SpecialStatus.PENDING)
                .count();
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}