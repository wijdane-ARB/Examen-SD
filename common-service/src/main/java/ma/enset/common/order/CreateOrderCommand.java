package ma.enset.common.order;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
public record CreateOrderCommand(@TargetAggregateIdentifier String id, String customerId, java.time.LocalDate orderDate, java.time.LocalDate deliveryDate, String deliveryAddress, java.util.List<OrderLine> items) {}
