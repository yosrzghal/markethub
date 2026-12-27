package com.markethub.catalog.messaging;

import java.math.BigDecimal;

public record ProductPublishedPayload(Long productId, Long vendorId, String name, BigDecimal price, int initialStock) {
}
