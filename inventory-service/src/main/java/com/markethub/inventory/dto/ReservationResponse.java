package com.markethub.inventory.dto;

public record ReservationResponse(Long orderId, String status, String reason) {
}
