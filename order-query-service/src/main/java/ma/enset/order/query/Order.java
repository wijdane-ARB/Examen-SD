package ma.enset.order.query;
import jakarta.persistence.*;
import ma.enset.common.order.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
@Entity @Table(name="orders") public class Order {
 @Id public String id; public String customerId,deliveryAddress; public LocalDate orderDate,deliveryDate;
 @Enumerated(EnumType.STRING) public OrderStatus status;
 @ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="order_items",joinColumns=@JoinColumn(name="order_id")) public List<OrderItem> items=new ArrayList<>();
 public BigDecimal total;
 protected Order(){} public Order(OrderCreatedEvent e){id=e.id(); customerId=e.customerId(); deliveryAddress=e.deliveryAddress();orderDate=e.orderDate();deliveryDate=e.deliveryDate();status=OrderStatus.CREE; total=BigDecimal.ZERO; for(OrderLine line:e.items()){items.add(new OrderItem(line));total=total.add(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())).multiply(BigDecimal.ONE.subtract(line.discount())));}}
}
