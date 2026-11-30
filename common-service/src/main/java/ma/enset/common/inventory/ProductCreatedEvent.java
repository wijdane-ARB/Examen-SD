package ma.enset.common.inventory;
public record ProductCreatedEvent(String id, String name, java.math.BigDecimal price, int quantity, ProductStatus status, String categoryId) {}
