package ma.enset.common.order;
public record OrderLine(String id,String productId,int quantity,java.math.BigDecimal unitPrice,java.math.BigDecimal discount) {}
