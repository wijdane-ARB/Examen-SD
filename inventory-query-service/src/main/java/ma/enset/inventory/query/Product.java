package ma.enset.inventory.query;
import jakarta.persistence.*;
import ma.enset.common.inventory.*;
@Entity @Table(name="products") public class Product { @Id public String id;  public String name;
 public java.math.BigDecimal price;
 public int quantity;
 @Enumerated(EnumType.STRING) public ProductStatus status;
 public String categoryId; protected Product(){} public Product(ProductCreatedEvent e){id=e.id(); name=e.name(); price=e.price(); quantity=e.quantity(); status=e.status(); categoryId=e.categoryId();} }
