package ma.enset.inventory.command;
import ma.enset.common.inventory.*;
import java.util.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/categories") public class CategoryCommandController {
 private final CommandGateway gateway;
 public CategoryCommandController(CommandGateway gateway) {this.gateway=gateway;}
 public record Request(String name, String description) {}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Map<String,String> create(@RequestBody Request r) {String id=UUID.randomUUID().toString(); gateway.sendAndWait(new CreateCategoryCommand(id,r.name(), r.description()));return Map.of("id",id);}
 
}
