package dromon.api.backend.modules.order.ucs;

import dromon.api.backend.modules.identity.enums.UserRole;

import dromon.api.backend.modules.order.dtos.OrderRes;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
class UC_GetOrderImpl implements UC_GetOrder {

    private final OrderRules rules;

    UC_GetOrderImpl(OrderRules rules) {
        this.rules = rules;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('MEAL_LEADER', 'SEGMENT_CLERK', 'MANAGEMENT')")
    public OrderRes execute(UUID orderId) {

        var user = rules.currentUser();
        var order = rules.findOrder(orderId);

        boolean canAccess = user.getRole() == UserRole.MEAL_LEADER
                || user.getRole() == UserRole.MANAGEMENT
                || (user.getRole() == UserRole.SEGMENT_CLERK
                && order.getRequestedBy().equals(user.getId()));

        if (!canAccess) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Pedido não encontrado."
            );
        }

        return OrderRes.from(order);
    }
}