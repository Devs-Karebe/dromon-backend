package dromon.api.backend.modules.order.ucs;


import dromon.api.backend.modules.order.domain.*;
import dromon.api.backend.modules.order.enums.*;
import dromon.api.backend.modules.order.repository.*;
import dromon.api.backend.modules.identity.domain.User;
import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.identity.repository.UserRepository;
import dromon.api.backend.modules.employee.domain.Employee;
import dromon.api.backend.modules.employee.repository.EmployeeRepository;
import dromon.api.backend.modules.worklocation.domain.WorkLocation;
import dromon.api.backend.modules.worklocation.repository.WorkLocationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Component
class OrderRules {

    private final UserRepository users;
    private final EmployeeRepository employees;
    private final WorkLocationRepository locations;
    private final OrderRepository orders;
    private final OrderItemRepository items;

    OrderRules(
            UserRepository users,
            EmployeeRepository employees,
            WorkLocationRepository locations,
            OrderRepository orders,
            OrderItemRepository items
    ) {
        this.users = users;
        this.employees = employees;
        this.locations = locations;
        this.orders = orders;
        this.items = items;
    }

    User currentUser() {
        var authentication = SecurityContextHolder
                .getContext().getAuthentication();

        if (authentication == null) {
            throw new AccessDeniedException("Acesso negado.");
        }

        return users.findByLogin(authentication.getName())
                .filter(User::isActive)
                .orElseThrow(() ->
                        new AccessDeniedException("Conta indisponível."));
    }

    User requireRole(UserRole role) {
        User user = currentUser();

        if (user.getRole() != role) {
            throw new AccessDeniedException("Acesso negado.");
        }

        return user;
    }

    Employee activeEmployee(UUID id) {
        if (id == null) {
            throw invalid("Funcionário não informado.");
        }

        return employees.findById(id)
                .filter(Employee::isActive)
                .orElseThrow(() ->
                        invalid("Funcionário indisponível."));
    }

    WorkLocation activeLocation(UUID id) {
        if (id == null) {
            throw invalid("Local não informado.");
        }

        return locations.findById(id)
                .filter(WorkLocation::isActive)
                .orElseThrow(() ->
                        invalid("Local de trabalho indisponível."));
    }

    Order findOrder(UUID id) {
        return orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido não encontrado."
                ));
    }

    Order findVersionedOrder(UUID id, long version) {
        Order order = findOrder(id);

        if (order.getVersion() != version) {
            throw new ResponseStatusException(
                    HttpStatus.PRECONDITION_FAILED,
                    "Versão do pedido desatualizada."
            );
        }

        return order;
    }

    List<OrderItem> conflicts(Order order, UUID employeeId) {
        return items.findConflictingItems(
                employeeId,
                order.getMealDate(),
                order.getMealType(),
                ItemStatus.ACTIVE,
                OrderStatus.REJECTED
        );
    }

    void validateEligibility(Order order) {
        activeLocation(order.getWorkLocationId());

        if (order.getMealCount() == 0
                || order.getPendingSpecialCount() > 0) {
            throw conflict("Pedido vazio ou com especiais pendentes.");
        }

        for (OrderItem item : order.getItems()) {
            if (!item.isEffective()) {
                continue;
            }

            activeEmployee(item.getEmployeeId());

            boolean duplicated = conflicts(
                    order, item.getEmployeeId()
            ).stream().anyMatch(other ->
                    !other.getId().equals(item.getId()));

            if (duplicated) {
                throw conflict("Duplicidade de refeição.");
            }
        }
    }

    static ResponseStatusException invalid(String message) {
        return new ResponseStatusException(
                HttpStatus.UNPROCESSABLE_ENTITY, message
        );
    }

    static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(
                HttpStatus.CONFLICT, message
        );
    }
}