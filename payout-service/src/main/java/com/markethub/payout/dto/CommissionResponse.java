package com.markethub.payout.dto;

import java.math.BigDecimal;

public record CommissionResponse(Long id, Long orderId, Long productId, Long vendorId,
                                 BigDecimal grossAmount, BigDecimal commissionAmount, BigDecimal netAmount,
                                 Long payoutId) {
}
