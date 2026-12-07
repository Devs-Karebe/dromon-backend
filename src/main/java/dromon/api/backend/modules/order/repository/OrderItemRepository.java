package dromon.api.backend.modules.order.repository;


import dromon.api.backend.modules.order.domain.OrderItem;
import dromon.api.backend.modules.order.enums.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, UUID> {

    @Query("""
        SELECT i FROM OrderItem i
        JOIN i.order o
        WHERE i.employeeId = :employeeId
          AND o.mealDate = :mealDate
          AND o.mealType = :mealType
          AND i.itemStatus = :itemStatus
          AND o.status <> :excludedStatus
        """)
    List<OrderItem> findConflictingItems(
            @Param("employeeId") UUID employeeId,
            @Param("mealDate") LocalDate mealDate,
            @Param("mealType") MealType mealType,
            @Param("itemStatus") ItemStatus itemStatus,
            @Param("excludedStatus") OrderStatus excludedStatus
    );
}
