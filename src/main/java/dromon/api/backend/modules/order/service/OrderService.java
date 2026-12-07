package dromon.api.backend.modules.order.service;


import dromon.api.backend.modules.order.cmds.*;
import dromon.api.backend.modules.order.dtos.*;
import dromon.api.backend.modules.order.ucs.*;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final UC_CreateOrder createOrder;
    private final UC_ListOrders listOrders;
    private final UC_GetOrder getOrder;
    private final UC_UpdateOrder updateOrder;
    private final UC_ReviewOrderItem reviewOrderItem;
    private final UC_ApproveOrder approveOrder;
    private final UC_RejectOrder rejectOrder;
    private final UC_ForwardOrder forwardOrders;

    public OrderService(
            UC_CreateOrder createOrder,
            UC_ListOrders listOrders,
            UC_GetOrder getOrder,
            UC_UpdateOrder updateOrder,
            UC_ReviewOrderItem reviewOrderItem,
            UC_ApproveOrder approveOrder,
            UC_RejectOrder rejectOrder,
            UC_ForwardOrder forwardOrders
    ) {
        this.createOrder = createOrder;
        this.listOrders = listOrders;
        this.getOrder = getOrder;
        this.updateOrder = updateOrder;
        this.reviewOrderItem = reviewOrderItem;
        this.approveOrder = approveOrder;
        this.rejectOrder = rejectOrder;
        this.forwardOrders = forwardOrders;
    }

    public OrderRes create(
            CreateOrderReq request,
            String idempotencyKey
    ) {
        return createOrder.execute(
                new CreateOrderCommand(
                        request.mealDate(),
                        request.mealType(),
                        request.authorizationCode(),
                        idempotencyKey,
                        mapItems(request.items())
                )
        );
    }

    public Page<OrderRes> list(
            ListOrdersCommand command
    ) {
        return listOrders.execute(command);
    }

    public OrderRes findById(UUID orderId) {
        return getOrder.execute(orderId);
    }

    public OrderRes update(
            UUID orderId,
            long version,
            UpdateOrderReq request
    ) {
        return updateOrder.execute(
                new UpdateOrderCommand(
                        orderId,
                        version,
                        request.workLocationId(),
                        request.removeItemIds(),
                        mapItems(request.addItems()),
                        request.reason()
                )
        );
    }

    public OrderRes reviewItem(
            UUID orderId,
            UUID itemId,
            long version,
            ReviewOrderItemReq request
    ) {
        return reviewOrderItem.execute(
                new ReviewOrderItemCommand(
                        orderId,
                        itemId,
                        version,
                        request.decision(),
                        request.preparation(),
                        request.reason()
                )
        );
    }

    public OrderRes approve(
            UUID orderId,
            long version
    ) {
        return approveOrder.execute(orderId, version);
    }

    public OrderRes reject(
            UUID orderId,
            long version,
            RejectOrderReq request
    ) {
        return rejectOrder.execute(
                orderId,
                version,
                request.reason()
        );
    }

    public ForwardOrdersRes forward(
            ForwardOrdersReq request,
            String idempotencyKey
    ) {

        var selections = request.orders().stream()
                .map(order -> new OrderSelectionCommand(
                        order.id(),
                        order.version()
                ))
                .toList();

        return forwardOrders.execute(
                new ForwardOrdersCommand(
                        selections,
                        idempotencyKey
                )
        );
    }

    private List<OrderItemCommand> mapItems(
            List<OrderItemReq> items
    ) {

        if (items == null) {
            return null;
        }

        return items.stream()
                .map(item -> new OrderItemCommand(
                        item.employeeId(),
                        item.requestedKind(),
                        item.preparation()
                ))
                .toList();
    }
}