package com.markethub.order.messaging;

import java.time.Instant;

public record StockRejectedEvent(String eventId, String type, int version, Instant occurredAt, Payload payload) {
    public record Payload(Long orderId, String reason) { }
}
