package dromon.api.backend.modules.order.repository;


import dromon.api.backend.modules.order.domain.Order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends
        JpaRepository<Order, UUID>,
        JpaSpecificationExecutor<Order> {

    Optional<Order> findByIdAndRequestedBy(
            UUID id,
            UUID requestedBy
    );

    Optional<Order> findByRequestedByAndIdempotencyKey(
            UUID requestedBy,
            String idempotencyKey
    );

    List<Order> findAllByForwardBatchId(UUID forwardBatchId);

    @Query(
            value = """
            SELECT 1
            FROM pg_advisory_xact_lock(74192001)
            """,
            nativeQuery = true
    )
    int lockOrderOperations();
}