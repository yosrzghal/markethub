package com.markethub.payout.messaging;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderConfirmedEvent(String eventId, String type, int version, Instant occurredAt, Payload payload) {
    public record Payload(Long orderId, String customerId, BigDecimal totalAmount, List<Line> lines) { }
    public record Line(Long productId, Long vendorId, int quantity, BigDecimal unitPrice) { }
}
