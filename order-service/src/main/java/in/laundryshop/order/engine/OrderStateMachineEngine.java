package in.laundryshop.order.engine;

import in.laundryshop.common.enums.OrderStatus;
import in.laundryshop.common.enums.PaymentStatus;
import in.laundryshop.common.exception.InvalidStateTransitionException;
import in.laundryshop.order.entity.OrderEntity;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static java.util.Map.entry;

@Component
public class OrderStateMachineEngine {

    // Valid state transitions mapping
    private static final Map<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = Map.ofEntries(
            entry(OrderStatus.ORDER_CREATED, EnumSet.of(OrderStatus.PICKUP_ASSIGNED, OrderStatus.RECEIVED, OrderStatus.CANCELLED)),
            entry(OrderStatus.PICKUP_ASSIGNED, EnumSet.of(OrderStatus.PICKUP_IN_PROGRESS, OrderStatus.CANCELLED)),
            entry(OrderStatus.PICKUP_IN_PROGRESS, EnumSet.of(OrderStatus.PICKED_UP, OrderStatus.CANCELLED)),
            entry(OrderStatus.PICKED_UP, EnumSet.of(OrderStatus.RECEIVED)),
            entry(OrderStatus.RECEIVED, EnumSet.of(OrderStatus.PROCESSING, OrderStatus.CANCELLED)),
            entry(OrderStatus.PROCESSING, EnumSet.of(OrderStatus.READY)),
            entry(OrderStatus.READY, EnumSet.of(OrderStatus.PAYMENT_PENDING, OrderStatus.PAID, OrderStatus.DROP_ASSIGNED, OrderStatus.COMPLETED)),
            entry(OrderStatus.PAYMENT_PENDING, EnumSet.of(OrderStatus.PAID, OrderStatus.CANCELLED)),
            entry(OrderStatus.PAID, EnumSet.of(OrderStatus.DROP_ASSIGNED, OrderStatus.COMPLETED)),
            entry(OrderStatus.DROP_ASSIGNED, EnumSet.of(OrderStatus.OUT_FOR_DELIVERY, OrderStatus.CANCELLED)),
            entry(OrderStatus.OUT_FOR_DELIVERY, EnumSet.of(OrderStatus.DELIVERED)),
            entry(OrderStatus.DELIVERED, EnumSet.of(OrderStatus.COMPLETED)),
            entry(OrderStatus.COMPLETED, EnumSet.noneOf(OrderStatus.class)),
            entry(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class))
    );

    public void validateTransition(OrderEntity order, OrderStatus targetStatus) {
        OrderStatus currentStatus = order.getCurrentStatus();

        if (currentStatus == targetStatus) {
            return;
        }

        Set<OrderStatus> allowed = VALID_TRANSITIONS.getOrDefault(currentStatus, Set.of());
        if (!allowed.contains(targetStatus)) {
            throw new InvalidStateTransitionException(currentStatus.name(), targetStatus.name());
        }

        // Business Rule 1: Pickup flows must not skip physical pickup
        if (order.isPickupRequired() && currentStatus == OrderStatus.ORDER_CREATED && targetStatus == OrderStatus.RECEIVED) {
            throw new InvalidStateTransitionException("Order requires pickup; cannot jump directly to RECEIVED without agent pickup");
        }

        // Business Rule 2: Cannot dispatch drop or complete if payment is required and pending
        if (targetStatus == OrderStatus.OUT_FOR_DELIVERY || targetStatus == OrderStatus.DELIVERED || targetStatus == OrderStatus.COMPLETED) {
            if (order.getPaymentStatus() != PaymentStatus.PAID && order.getTotalAmount().doubleValue() > 0) {
                // If walk-in completing at counter, allow if moving to PAID simultaneously
                if (targetStatus != OrderStatus.COMPLETED) {
                    throw new InvalidStateTransitionException("Cannot proceed to delivery/completion while order payment is pending");
                }
            }
        }

        // Business Rule 3: Cancelled orders are terminal
        if (currentStatus == OrderStatus.CANCELLED) {
            throw new InvalidStateTransitionException("Cancelled orders cannot be altered");
        }
    }
}
