package ma.enset.order.command;
import ma.enset.common.order.*;
import java.util.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/orders") public class OrderCommandController {
 private final CommandGateway gateway;
 public OrderCommandController(CommandGateway gateway) {this.gateway=gateway;}
 public record Request(String customerId, java.time.LocalDate orderDate, java.time.LocalDate deliveryDate, String deliveryAddress, java.util.List<OrderLine> items) {}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Map<String,String> create(@RequestBody Request r) {String id=UUID.randomUUID().toString(); gateway.sendAndWait(new CreateOrderCommand(id,r.customerId(), r.orderDate(), r.deliveryDate(), r.deliveryAddress(), r.items()));return Map.of("id",id);}
 @PatchMapping("/{id}/status") public void status(@PathVariable String id,@RequestBody StatusRequest r){ gateway.sendAndWait(new ChangeOrderStatusCommand(id,r.status())); } public record StatusRequest(OrderStatus status){}
}
