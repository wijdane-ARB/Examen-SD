package ma.enset.order.query;
import jakarta.persistence.*; import java.math.BigDecimal; import java.util.UUID; import ma.enset.common.order.OrderLine;
@Embeddable public class OrderItem { public String lineId,productId; public int quantity; public BigDecimal unitPrice,discount; protected OrderItem(){} public OrderItem(OrderLine l){lineId=l.id();productId=l.productId();quantity=l.quantity();unitPrice=l.unitPrice();discount=l.discount();}}
