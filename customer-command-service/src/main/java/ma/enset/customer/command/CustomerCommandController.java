package ma.enset.customer.command;

import java.util.Map;
import java.util.UUID;
import ma.enset.common.customer.CreateCustomerCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerCommandController {
    private final CommandGateway gateway;
    public CustomerCommandController(CommandGateway gateway) { this.gateway = gateway; }
    public record Request(String name, String address, String email, String phone) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,String> create(@RequestBody Request request) {
        String id = UUID.randomUUID().toString();
        gateway.sendAndWait(new CreateCustomerCommand(id, request.name(), request.address(), request.email(), request.phone()));
        return Map.of("id", id);
    }
}
