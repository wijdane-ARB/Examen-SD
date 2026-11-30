package ma.enset.common.order;
public record OrderCreatedEvent(String id, String customerId, java.time.LocalDate orderDate, java.time.LocalDate deliveryDate, String deliveryAddress, java.util.List<OrderLine> items) {}
