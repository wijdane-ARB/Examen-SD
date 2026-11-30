package ma.enset.common.order;
public record OrderStatusChangedEvent(String id,OrderStatus status) {}
