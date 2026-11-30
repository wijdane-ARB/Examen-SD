package ma.enset.inventory.query;
import java.util.List; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/categories") public class CategoryQueryController {private final CategoryRepository repo; public CategoryQueryController(CategoryRepository repo){this.repo=repo;} @GetMapping public List<Category> all(){return repo.findAll();} @GetMapping("/{id}") public ResponseEntity<Category> byId(@PathVariable String id){return ResponseEntity.of(repo.findById(id));}}
