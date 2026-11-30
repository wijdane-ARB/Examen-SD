package ma.enset.inventory.query;
import jakarta.persistence.*;
import ma.enset.common.inventory.*;
@Entity @Table(name="categories") public class Category { @Id public String id;  public String name;
 public String description; protected Category(){} public Category(CategoryCreatedEvent e){id=e.id(); name=e.name(); description=e.description();} }
