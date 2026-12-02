package in.laundryshop.common.enums;

public enum OrderStatus {
    ORDER_CREATED,
    PICKUP_ASSIGNED,
    PICKUP_IN_PROGRESS,
    PICKED_UP,
    RECEIVED,
    PROCESSING,
    READY,
    PAYMENT_PENDING,
    PAID,
    DROP_ASSIGNED,
    OUT_FOR_DELIVERY,
    DELIVERED,
    COMPLETED,
    CANCELLED;

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED;
    }
}
