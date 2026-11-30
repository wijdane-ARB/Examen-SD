package ma.enset.common.inventory;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
public record CreateProductCommand(@TargetAggregateIdentifier String id, String name, java.math.BigDecimal price, int quantity, ProductStatus status, String categoryId) {}
