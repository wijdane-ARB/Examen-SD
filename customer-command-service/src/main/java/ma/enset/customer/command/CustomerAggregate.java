package ma.enset.customer.command;

import ma.enset.common.customer.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class CustomerAggregate {
    @AggregateIdentifier private String id;
    private String name, address, email, phone;
    protected CustomerAggregate() {}

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand cmd) {
        if (cmd.name() == null || cmd.name().isBlank()) throw new IllegalArgumentException("Name is required");
        apply(new CustomerCreatedEvent(cmd.id(), cmd.name(), cmd.address(), cmd.email(), cmd.phone()));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        id = event.id(); name = event.name(); address = event.address(); email = event.email(); phone = event.phone();
    }
}
