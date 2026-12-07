package dromon.api.backend.modules.order.ucs;

import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.order.cmds.ReviewOrderItemCommand;
import dromon.api.backend.modules.order.dtos.OrderRes;
import dromon.api.backend.modules.order.repository.OrderRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_ReviewOrderItemImpl implements UC_ReviewOrderItem {

    private final OrderRepository repository;
    private final OrderRules rules;

    UC_ReviewOrderItemImpl(
            OrderRepository repository,
            OrderRules rules
    ) {
        this.repository = repository;
        this.rules = rules;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public OrderRes execute(ReviewOrderItemCommand command) {

        repository.lockOrderOperations();

        var user = rules.requireRole(UserRole.MEAL_LEADER);

        var order = rules.findVersionedOrder(
                command.orderId(), command.version()
        );

        var item = order.getItems().stream()
                .filter(i -> i.getId().equals(command.itemId()))
                .findFirst()
                .orElseThrow(() ->
                        OrderRules.invalid("Item não encontrado."));

        if (command.decision() == null) {
            throw OrderRules.invalid("Decisão obrigatória.");
        }

        switch (command.decision()) {
            case APPROVE -> item.approveSpecial(
                    user.getId(),
                    command.preparation()
            );

            case REJECT_CANCEL -> item.rejectSpecial(
                    user.getId(),
                    command.reason()
            );
        }

        order.registerAdjustment(
                user.getId(), "Revisão de refeição especial."
        );

        repository.saveAndFlush(order);

        return OrderRes.from(order);
    }
}