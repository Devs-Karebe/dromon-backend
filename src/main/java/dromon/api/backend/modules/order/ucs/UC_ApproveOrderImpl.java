package dromon.api.backend.modules.order.ucs;

import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.order.dtos.OrderRes;
import dromon.api.backend.modules.order.repository.OrderRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
class UC_ApproveOrderImpl implements UC_ApproveOrder {

    private final OrderRepository repository;
    private final OrderRules rules;

    UC_ApproveOrderImpl(
            OrderRepository repository,
            OrderRules rules
    ) {
        this.repository = repository;
        this.rules = rules;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public OrderRes execute(UUID orderId, long version) {

        repository.lockOrderOperations();

        var user = rules.requireRole(UserRole.MEAL_LEADER);
        var order = rules.findVersionedOrder(orderId, version);

        rules.validateEligibility(order);

        order.approve(user.getId());

        repository.saveAndFlush(order);

        return OrderRes.from(order);
    }
}
