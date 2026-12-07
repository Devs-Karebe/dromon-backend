package dromon.api.backend.modules.order.ucs;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import dromon.api.backend.modules.authorization.security.AuthorizationCodeSecurity;
import dromon.api.backend.modules.authorization.service.AuthorizationCodeService;
import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.order.cmds.CreateOrderCommand;
import dromon.api.backend.modules.order.domain.*;
import dromon.api.backend.modules.order.dtos.OrderRes;
import dromon.api.backend.modules.order.enums.*;
import dromon.api.backend.modules.order.repository.OrderRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.UUID;

@Component
class UC_CreateOrderImpl implements UC_CreateOrder {

    private final OrderRepository repository;
    private final AuthorizationCodeService authorizationService;
    private final AuthorizationCodeSecurity security;
    private final ObjectMapper objectMapper;
    private final OrderRules rules;

    UC_CreateOrderImpl(
            OrderRepository repository,
            AuthorizationCodeService authorizationService,
            AuthorizationCodeSecurity security,
            ObjectMapper objectMapper,
            OrderRules rules
    ) {
        this.repository = repository;
        this.authorizationService = authorizationService;
        this.security = security;
        this.objectMapper = objectMapper;
        this.rules = rules;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('SEGMENT_CLERK')")
    public OrderRes execute(CreateOrderCommand command) {

        repository.lockOrderOperations();

        var user = rules.requireRole(UserRole.SEGMENT_CLERK);

        rules.activeEmployee(user.getEmployeeId());

        var location = rules.activeLocation(
                user.getWorkLocationId()
        );

        if (command.idempotencyKey() == null
                || command.idempotencyKey().isBlank()
                || command.idempotencyKey().length() > 128) {
            throw OrderRules.invalid("Chave de idempotência inválida.");
        }

        String fingerprint = fingerprint(command);

        var previous = repository
                .findByRequestedByAndIdempotencyKey(
                        user.getId(),
                        command.idempotencyKey()
                );

        if (previous.isPresent()) {
            Order existing = previous.get();

            if (!existing.getRequestFingerprint().equals(fingerprint)) {
                throw OrderRules.conflict(
                        "Chave de idempotência reutilizada."
                );
            }

            return OrderRes.from(existing);
        }

        if (command.mealDate() == null
                || command.mealType() == null
                || command.items() == null
                || command.items().isEmpty()) {
            throw OrderRules.invalid("Dados do pedido incompletos.");
        }

        UUID authorizationCodeId = authorizationService.validate(
                command.authorizationCode()
        );

        Order order = new Order(
                user.getId(),
                location.getId(),
                authorizationCodeId,
                command.mealDate(),
                command.mealType(),
                location.getName(),
                command.idempotencyKey(),
                fingerprint
        );

        var employeeIds = new HashSet<UUID>();

        for (var item : command.items()) {

            if (item == null || item.requestedKind() == null) {
                throw OrderRules.invalid("Item inválido.");
            }

            if (!employeeIds.add(item.employeeId())) {
                throw OrderRules.invalid(
                        "Funcionário duplicado no pedido."
                );
            }

            var employee = rules.activeEmployee(item.employeeId());

            order.addItem(
                    employee.getId(),
                    employee.getName(),
                    item.requestedKind(),
                    item.preparation()
            );
        }

        repository.saveAndFlush(order);

        for (OrderItem newItem : order.getItems()) {

            var conflicts = rules.conflicts(
                    order,
                    newItem.getEmployeeId()
            );

            for (OrderItem previousItem : conflicts) {

                Order previousOrder = previousItem.getOrder();

                if (previousOrder.getId().equals(order.getId())) {
                    continue;
                }

                if (previousOrder.getStatus() == OrderStatus.FORWARDED) {
                    throw OrderRules.conflict(
                            "Funcionário já possui refeição encaminhada."
                    );
                }

                previousItem.supersede(newItem.getId());

                previousOrder.registerAdjustment(
                        user.getId(),
                        "Item substituído por solicitação mais recente."
                );
            }
        }

        repository.flush();

        return OrderRes.from(order);
    }

    private String fingerprint(CreateOrderCommand command) {
        try {
            return security.mac(
                    "order:create:" +
                            objectMapper.writeValueAsString(command)
            );
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Não foi possível processar o pedido.",
                    exception
            );
        }
    }
}
