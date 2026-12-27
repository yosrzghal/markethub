package com.markethub.payout.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PayoutResponse(Long id, Long vendorId, BigDecimal grossAmount, BigDecimal commissionAmount,
                             BigDecimal netAmount, String status, Instant scheduledAt) {
}
