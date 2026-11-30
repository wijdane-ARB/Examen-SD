package ma.enset.customer.query;

import ma.enset.common.customer.CustomerCreatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ProcessingGroup("customer-projection")
public class CustomerProjection {
    private final CustomerRepository repository;
    public CustomerProjection(CustomerRepository repository) { this.repository=repository; }

    @EventHandler
    @Transactional
    public void on(CustomerCreatedEvent event) {
        repository.save(new Customer(event.id(), event.name(), event.address(), event.email(), event.phone()));
    }
}
