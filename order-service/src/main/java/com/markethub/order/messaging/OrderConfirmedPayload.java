package com.markethub.order.messaging;

import java.math.BigDecimal;
import java.util.List;

public record OrderConfirmedPayload(Long orderId, String customerId, BigDecimal totalAmount, List<Line> lines) {
    public record Line(Long productId, Long vendorId, int quantity, BigDecimal unitPrice) { }
}
