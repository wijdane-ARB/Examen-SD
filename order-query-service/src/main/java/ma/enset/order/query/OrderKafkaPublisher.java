package ma.enset.order.query;
import ma.enset.common.order.OrderCreatedEvent;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component @ProcessingGroup("order-kafka-publisher")
public class OrderKafkaPublisher {
 private final KafkaTemplate<String,String> kafka;
 public OrderKafkaPublisher(KafkaTemplate<String,String> kafka){this.kafka=kafka;}
 @EventHandler public void on(OrderCreatedEvent event,@Timestamp Instant timestamp) throws Exception {
  BigDecimal total=event.items().stream().map(line->line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())).multiply(BigDecimal.ONE.subtract(line.discount()))).reduce(BigDecimal.ZERO,BigDecimal::add);
  kafka.send("orders-created",null,timestamp.toEpochMilli(),event.id(),total.toPlainString()).get(10,TimeUnit.SECONDS);
  System.out.println("Order published to Kafka: "+event.id()+" total="+total);
 }
}
