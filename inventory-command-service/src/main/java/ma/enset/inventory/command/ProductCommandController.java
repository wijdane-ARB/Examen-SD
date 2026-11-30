package ma.enset.inventory.command;
import ma.enset.common.inventory.*;
import java.util.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/products") public class ProductCommandController {
 private final CommandGateway gateway;
 public ProductCommandController(CommandGateway gateway) {this.gateway=gateway;}
 public record Request(String name, java.math.BigDecimal price, int quantity, ProductStatus status, String categoryId) {}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Map<String,String> create(@RequestBody Request r) {String id=UUID.randomUUID().toString(); gateway.sendAndWait(new CreateProductCommand(id,r.name(), r.price(), r.quantity(), r.status(), r.categoryId()));return Map.of("id",id);}
 
}
