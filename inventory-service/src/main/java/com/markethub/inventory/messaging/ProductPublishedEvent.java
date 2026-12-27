package com.markethub.inventory.messaging;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductPublishedEvent(String eventId, String type, int version, Instant occurredAt, Payload payload) {
    public record Payload(Long productId, Long vendorId, String name, BigDecimal price, int initialStock) { }
}
