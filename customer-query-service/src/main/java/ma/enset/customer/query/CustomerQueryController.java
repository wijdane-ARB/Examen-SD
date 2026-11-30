package ma.enset.customer.query;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerQueryController {
    private final CustomerRepository repository;
    public CustomerQueryController(CustomerRepository repository) { this.repository=repository; }
    @GetMapping public List<Customer> all() { return repository.findAll(); }
    @GetMapping("/{id}") public ResponseEntity<Customer> byId(@PathVariable String id) {
        return ResponseEntity.of(repository.findById(id));
    }
}
