package dromon.api.backend.modules.order.ucs;

import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.order.cmds.UpdateOrderCommand;
import dromon.api.backend.modules.order.dtos.OrderRes;
import dromon.api.backend.modules.order.repository.OrderRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_UpdateOrderImpl implements UC_UpdateOrder {

    private final OrderRepository repository;
    private final OrderRules rules;

    UC_UpdateOrderImpl(
            OrderRepository repository,
            OrderRules rules
    ) {
        this.repository = repository;
        this.rules = rules;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public OrderRes execute(UpdateOrderCommand command) {

        repository.lockOrderOperations();

        var user = rules.requireRole(UserRole.MEAL_LEADER);

        var order = rules.findVersionedOrder(
                command.orderId(), command.version()
        );

        order.requireEditable();

        if (command.reason() == null || command.reason().isBlank()) {
            throw OrderRules.invalid("Informe o motivo do ajuste.");
        }

        if (command.workLocationId() != null) {

            var location = rules.activeLocation(
                    command.workLocationId()
            );

            order.changeLocation(
                    location.getId(), location.getName()
            );
        }

        if (command.removeItemIds() != null) {
            for (var itemId : command.removeItemIds()) {

                var item = order.getItems().stream()
                        .filter(i -> i.getId().equals(itemId))
                        .findFirst()
                        .orElseThrow(() ->
                                OrderRules.invalid("Item não encontrado."));

                item.cancel(user.getId(), command.reason());
            }
        }

        if (command.addItems() != null) {
            for (var item : command.addItems()) {

                var employee = rules.activeEmployee(item.employeeId());

                if (!rules.conflicts(order, employee.getId()).isEmpty()) {
                    throw OrderRules.conflict(
                            "Funcionário já possui solicitação."
                    );
                }

                order.addItem(
                        employee.getId(),
                        employee.getName(),
                        item.requestedKind(),
                        item.preparation()
                );
            }
        }

        order.registerAdjustment(user.getId(), command.reason());

        repository.saveAndFlush(order);

        return OrderRes.from(order);
    }
}