package ma.enset.inventory.command;
import ma.enset.common.inventory.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
@Aggregate public class CategoryAggregate {
 @AggregateIdentifier private String id;
 private String name;
private String description;
 protected CategoryAggregate() {}
 @CommandHandler public CategoryAggregate(CreateCategoryCommand cmd) { if (cmd.name()==null || cmd.name().isBlank()) throw new IllegalArgumentException("Name required"); apply(new CategoryCreatedEvent(cmd.id(), cmd.name(), cmd.description())); }
 @EventSourcingHandler public void on(CategoryCreatedEvent e) { id=e.id(); name=e.name(); description=e.description();  }
 
}
