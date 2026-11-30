package ma.enset.order.command;
import ma.enset.common.order.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
@Aggregate public class OrderAggregate {
 @AggregateIdentifier private String id;
 private String customerId;
private java.time.LocalDate orderDate;
private java.time.LocalDate deliveryDate;
private String deliveryAddress;
private java.util.List<OrderLine> items;
 protected OrderAggregate() {}
 @CommandHandler public OrderAggregate(CreateOrderCommand cmd) { if(cmd.customerId()==null || cmd.orderDate()==null || cmd.deliveryAddress()==null || cmd.items()==null || cmd.items().isEmpty()) throw new IllegalArgumentException("Invalid order"); for(OrderLine i:cmd.items()) { if(i.productId()==null || i.quantity()<=0 || i.unitPrice()==null || i.unitPrice().signum()<0 || i.discount()==null || i.discount().signum()<0 || i.discount().compareTo(java.math.BigDecimal.ONE)>0) throw new IllegalArgumentException("Invalid order line"); } apply(new OrderCreatedEvent(cmd.id(), cmd.customerId(), cmd.orderDate(), cmd.deliveryDate(), cmd.deliveryAddress(), cmd.items())); }
 @EventSourcingHandler public void on(OrderCreatedEvent e) { id=e.id(); customerId=e.customerId(); orderDate=e.orderDate(); deliveryDate=e.deliveryDate(); deliveryAddress=e.deliveryAddress(); items=e.items(); status=OrderStatus.CREE; }
 private OrderStatus status;
 @CommandHandler public void handle(ChangeOrderStatusCommand cmd) {
   if(cmd.status()==null || !(switch(status){case CREE -> cmd.status()==OrderStatus.ACTIVE || cmd.status()==OrderStatus.ABANDONNE; case ACTIVE -> cmd.status()==OrderStatus.EN_PREPARATION || cmd.status()==OrderStatus.ABANDONNE; case EN_PREPARATION -> cmd.status()==OrderStatus.EXPEDIE; case EXPEDIE -> cmd.status()==OrderStatus.LIVRE; default -> false;})) throw new IllegalArgumentException("Invalid status transition");
   apply(new OrderStatusChangedEvent(id,cmd.status()));
 }
 @EventSourcingHandler public void on(OrderStatusChangedEvent e){status=e.status();}
}
