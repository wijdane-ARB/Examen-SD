package ma.enset.inventory.command;
import ma.enset.common.inventory.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
@Aggregate public class ProductAggregate {
 @AggregateIdentifier private String id;
 private String name;
private java.math.BigDecimal price;
private int quantity;
private ProductStatus status;
private String categoryId;
 protected ProductAggregate() {}
 @CommandHandler public ProductAggregate(CreateProductCommand cmd) { if(cmd.name()==null || cmd.name().isBlank() || cmd.price()==null || cmd.price().signum()<0 || cmd.quantity()<0 || cmd.status()==null || cmd.categoryId()==null) throw new IllegalArgumentException("Invalid product"); apply(new ProductCreatedEvent(cmd.id(), cmd.name(), cmd.price(), cmd.quantity(), cmd.status(), cmd.categoryId())); }
 @EventSourcingHandler public void on(ProductCreatedEvent e) { id=e.id(); name=e.name(); price=e.price(); quantity=e.quantity(); status=e.status(); categoryId=e.categoryId();  }
 
}
