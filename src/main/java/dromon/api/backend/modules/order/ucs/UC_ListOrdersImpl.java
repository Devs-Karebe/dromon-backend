package dromon.api.backend.modules.order.ucs;

import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.order.cmds.ListOrdersCommand;
import dromon.api.backend.modules.order.domain.Order;
import dromon.api.backend.modules.order.dtos.OrderRes;
import dromon.api.backend.modules.order.repository.OrderRepository;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Component
class UC_ListOrdersImpl implements UC_ListOrders {

    private final OrderRepository repository;
    private final OrderRules rules;

    UC_ListOrdersImpl(
            OrderRepository repository,
            OrderRules rules
    ) {
        this.repository = repository;
        this.rules = rules;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('MEAL_LEADER', 'SEGMENT_CLERK', 'MANAGEMENT')")
    public Page<OrderRes> execute(ListOrdersCommand command) {

        var user = rules.currentUser();

        if (command.page() < 0
                || command.size() < 1
                || command.size() > 100) {
            throw OrderRules.invalid("Paginação inválida.");
        }

        if (command.from() != null
                && command.to() != null
                && command.from().isAfter(command.to())) {
            throw OrderRules.invalid("Período inválido.");
        }

        Specification<Order> specification = (root, query, cb) -> {

            var predicates = new ArrayList<Predicate>();

            if (user.getRole() == UserRole.SEGMENT_CLERK) {
                predicates.add(cb.equal(
                        root.get("requestedBy"), user.getId()
                ));
            }

            if (user.getRole() == UserRole.MEAL_LEADER) {
                if (user.getWorkLocationId() != null) {
                    predicates.add(cb.equal(
                            root.get("workLocationId"), user.getWorkLocationId()
                    ));
                }
            }

            if (user.getRole() == UserRole.MANAGEMENT) {
                // MANAGEMENT can view all orders without user or location restriction
            }

            if (command.from() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("mealDate"), command.from()
                ));
            }

            if (command.to() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("mealDate"), command.to()
                ));
            }

            if (command.status() != null) {
                predicates.add(cb.equal(
                        root.get("status"), command.status()
                ));
            }

            if (command.mealType() != null) {
                predicates.add(cb.equal(
                        root.get("mealType"), command.mealType()
                ));
            }

            if (command.workLocationId() != null) {
                predicates.add(cb.equal(
                        root.get("workLocationId"),
                        command.workLocationId()
                ));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };

        var pageable = PageRequest.of(
                command.page(),
                command.size(),
                Sort.by("submittedAt").descending()
                        .and(Sort.by("id").ascending())
        );

        return repository.findAll(specification, pageable)
                .map(OrderRes::from);
    }
}