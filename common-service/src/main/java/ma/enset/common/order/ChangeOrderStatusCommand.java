package ma.enset.common.order;
import org.axonframework.modelling.command.TargetAggregateIdentifier; public record ChangeOrderStatusCommand(@TargetAggregateIdentifier String id,OrderStatus status) {}
