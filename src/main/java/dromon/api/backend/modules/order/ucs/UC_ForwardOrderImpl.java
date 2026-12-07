package dromon.api.backend.modules.order.ucs;

import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.order.cmds.ForwardOrdersCommand;
import dromon.api.backend.modules.order.domain.Order;
import dromon.api.backend.modules.order.dtos.ForwardOrdersRes;
import dromon.api.backend.modules.order.enums.OrderStatus;
import dromon.api.backend.modules.order.repository.OrderRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

@Component
class UC_ForwardOrderImpl implements UC_ForwardOrder {

    private final OrderRepository repository;
    private final OrderRules rules;

    UC_ForwardOrderImpl(
            OrderRepository repository,
            OrderRules rules
    ) {
        this.repository = repository;
        this.rules = rules;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ForwardOrdersRes execute(ForwardOrdersCommand command) {

        repository.lockOrderOperations();

        var user = rules.requireRole(UserRole.MEAL_LEADER);

        if (command.idempotencyKey() == null
                || command.idempotencyKey().isBlank()
                || command.idempotencyKey().length() > 128
                || command.orders() == null
                || command.orders().isEmpty()) {

            throw OrderRules.invalid("Encaminhamento inválido.");
        }

        var versions = new HashMap<UUID, Long>();

        for (var selection : command.orders()) {
            if (versions.putIfAbsent(
                    selection.id(), selection.version()
            ) != null) {
                throw OrderRules.invalid("Pedido repetido na seleção.");
            }
        }

        UUID batchId = UUID.nameUUIDFromBytes(
                ("forward:" + user.getId() + ":" +
                        command.idempotencyKey())
                        .getBytes(StandardCharsets.UTF_8)
        );

        var existing = repository.findAllByForwardBatchId(batchId);

        if (!existing.isEmpty()) {

            boolean matches = existing.size() == versions.size()
                    && existing.stream().allMatch(order ->
                    versions.containsKey(order.getId())
                            && order.getVersion() ==
                            versions.get(order.getId()) + 1L
            );

            if (!matches) {
                throw OrderRules.conflict(
                        "Chave de idempotência reutilizada."
                );
            }

            return ForwardOrdersRes.from(batchId, existing);
        }

        var orders = new ArrayList<Order>();

        for (var selection : command.orders()) {

            var order = rules.findVersionedOrder(
                    selection.id(), selection.version()
            );

            if (order.getStatus() != OrderStatus.APPROVED) {
                throw OrderRules.conflict("Pedido não aprovado.");
            }

            rules.validateEligibility(order);

            orders.add(order);
        }

        orders.forEach(order ->
                order.forward(user.getId(), batchId)
        );

        repository.saveAllAndFlush(orders);

        return ForwardOrdersRes.from(batchId, orders);
    }
}
