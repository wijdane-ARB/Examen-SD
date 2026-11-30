package ma.enset.order.query;
import java.util.List; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/orders") public class OrderQueryController {private final OrderRepository repo; public OrderQueryController(OrderRepository repo){this.repo=repo;} @GetMapping public List<Order> all(){return repo.findAll();} @GetMapping("/{id}") public ResponseEntity<Order> byId(@PathVariable String id){return ResponseEntity.of(repo.findById(id));}}
