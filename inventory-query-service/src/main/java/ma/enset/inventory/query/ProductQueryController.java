package ma.enset.inventory.query;
import java.util.List; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/products") public class ProductQueryController {private final ProductRepository repo; public ProductQueryController(ProductRepository repo){this.repo=repo;} @GetMapping public List<Product> all(){return repo.findAll();} @GetMapping("/{id}") public ResponseEntity<Product> byId(@PathVariable String id){return ResponseEntity.of(repo.findById(id));}}
