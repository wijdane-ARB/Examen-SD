package ma.enset.analytics;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListMap;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.web.bind.annotation.*;

@Configuration
public class OrderAnalytics {
 private final ConcurrentSkipListMap<Long, WindowResult> latest = new ConcurrentSkipListMap<>();
 public record WindowResult(String windowStart, String windowEnd, long count, BigDecimal total) {}
 @Bean NewTopic ordersTopic(){return TopicBuilder.name("orders-created").partitions(1).replicas(1).build();}
 @Bean NewTopic analyticsTopic(){return TopicBuilder.name("orders-analytics").partitions(1).replicas(1).build();}
 @Bean KStream<String,String> orderStream(StreamsBuilder builder){
  KStream<String,String> source=builder.stream("orders-created",Consumed.with(Serdes.String(),Serdes.String()));
  source.selectKey((id,total)->"orders")
    .groupByKey(Grouped.with(Serdes.String(),Serdes.String()))
    .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5)))
    .aggregate(()->"0,0",(key,value,previous)->{
       String[] parts=previous.split(",",2);
       return (Long.parseLong(parts[0])+1)+","+new BigDecimal(parts[1]).add(new BigDecimal(value)).toPlainString();
    },Materialized.with(Serdes.String(),Serdes.String()))
    .toStream().map((window,value)->{
       long start=window.window().start();
       String[] parts=value.split(",",2);
       WindowResult result=new WindowResult(Instant.ofEpochMilli(start).toString(),Instant.ofEpochMilli(window.window().end()).toString(),Long.parseLong(parts[0]),new BigDecimal(parts[1]));
       latest.put(start,result);
       while(latest.size()>100) latest.pollFirstEntry();
       String json="{\"windowStart\":\""+result.windowStart()+"\",\"windowEnd\":\""+result.windowEnd()+"\",\"count\":"+result.count()+",\"total\":"+result.total().toPlainString()+"}";
       System.out.println("ORDER ANALYTICS: "+json);
       return KeyValue.pair(Long.toString(start),json);
    }).to("orders-analytics",Produced.with(Serdes.String(),Serdes.String()));
  return source;
 }
 public List<WindowResult> results(){return List.copyOf(latest.descendingMap().values());}
}

@RestController @RequestMapping("/api/analytics")
class AnalyticsController {
 private final OrderAnalytics analytics;
 AnalyticsController(OrderAnalytics analytics){this.analytics=analytics;}
 @GetMapping public List<OrderAnalytics.WindowResult> get(){return analytics.results();}
}
