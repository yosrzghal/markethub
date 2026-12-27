package com.markethub.payout.service;

import com.markethub.payout.domain.Commission;
import com.markethub.payout.domain.Payout;
import com.markethub.payout.dto.PayoutResponse;
import com.markethub.payout.exception.NotFoundException;
import com.markethub.payout.messaging.EventPublisher;
import com.markethub.payout.messaging.PayoutScheduledPayload;
import com.markethub.payout.repository.CommissionRepository;
import com.markethub.payout.repository.PayoutRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PayoutService {
    private static final Logger log = LoggerFactory.getLogger(PayoutService.class);

    private final CommissionRepository commissions;
    private final PayoutRepository payouts;
    private final EventPublisher events;

    public PayoutService(CommissionRepository commissions, PayoutRepository payouts, EventPublisher events) {
        this.commissions = commissions;
        this.payouts = payouts;
        this.events = events;
    }

    /**
     * Lot de reversement : regroupe les commissions non encore reversées par vendeur,
     * crée un reversement par vendeur et publie PayoutScheduled (après commit).
     */
    @Transactional
    public List<PayoutResponse> scheduleWeeklyPayouts() {
        Instant lundi = java.time.LocalDate.now(java.time.ZoneOffset.UTC)
                .with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                .atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
        Map<Long, List<Commission>> byVendor = commissions.findByPayoutIdIsNull().stream()
                .collect(Collectors.groupingBy(Commission::getVendorId, TreeMap::new, Collectors.toList()));
        List<PayoutResponse> created = new ArrayList<>();
        for (Map.Entry<Long, List<Commission>> e : byVendor.entrySet()) {
            if (payouts.existsByVendorIdAndScheduledAtAfter(e.getKey(), lundi)) continue;
            BigDecimal gross = sum(e.getValue(), Commission::getGrossAmount);
            BigDecimal commission = sum(e.getValue(), Commission::getCommissionAmount);
            BigDecimal net = sum(e.getValue(), Commission::getNetAmount);
            Payout payout = payouts.save(new Payout(e.getKey(), gross, commission, net));
            e.getValue().forEach(c -> c.attachTo(payout.getId()));
            events.publish("PayoutScheduled", "payout.scheduled", new PayoutScheduledPayload(
                    payout.getId(), payout.getVendorId(), gross, commission, net, payout.getScheduledAt()));
            created.add(toResponse(payout));
        }
        log.info("Lot de reversement : {} reversement(s) planifié(s)", created.size());
        return created;
    }

    @Transactional(readOnly = true)
    public List<PayoutResponse> list() {
        return payouts.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PayoutResponse get(Long id) {
        return payouts.findById(id).map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Reversement introuvable : " + id));
    }

    private static BigDecimal sum(List<Commission> list, java.util.function.Function<Commission, BigDecimal> f) {
        return list.stream().map(f).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private PayoutResponse toResponse(Payout p) {
        return new PayoutResponse(p.getId(), p.getVendorId(), p.getGrossAmount(), p.getCommissionAmount(),
                p.getNetAmount(), p.getStatus(), p.getScheduledAt());
    }
}
