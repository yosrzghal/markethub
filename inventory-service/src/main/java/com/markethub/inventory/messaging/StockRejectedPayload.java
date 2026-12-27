package com.markethub.inventory.messaging;

public record StockRejectedPayload(Long orderId, String reason) {
}
