package com.markethub.payout.messaging;

import java.math.BigDecimal;
import java.time.Instant;

public record PayoutScheduledPayload(Long payoutId, Long vendorId, BigDecimal grossAmount,
                                     BigDecimal commissionAmount, BigDecimal netAmount, Instant scheduledAt) {
}
