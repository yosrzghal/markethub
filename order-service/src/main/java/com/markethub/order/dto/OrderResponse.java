package com.markethub.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(Long id, String customerId, String status, String rejectionReason,
                            BigDecimal totalAmount, Instant createdAt,
                            List<Line> lines, List<VendorTotal> vendorTotals) {
    public record Line(Long productId, Long vendorId, String productName, int quantity, BigDecimal unitPrice) { }

    /** Sous-total par vendeur : une commande peut contenir des produits de plusieurs vendeurs. */
    public record VendorTotal(Long vendorId, BigDecimal amount) { }
}
