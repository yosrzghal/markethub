package com.markethub.payout.service;

import com.markethub.payout.domain.Commission;
import com.markethub.payout.dto.CommissionResponse;
import com.markethub.payout.messaging.OrderConfirmedEvent;
import com.markethub.payout.repository.CommissionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Règle de gestion : la commission est calculée à chaque vente (ligne de commande confirmée). */
@Service
public class CommissionService {
    private static final Logger log = LoggerFactory.getLogger(CommissionService.class);

    private final CommissionRepository commissions;
    private final IdempotencyGuard guard;
    private final BigDecimal rate;

    public CommissionService(CommissionRepository commissions, IdempotencyGuard guard,
                             @Value("${payout.commission-rate:0.10}") BigDecimal rate) {
        this.commissions = commissions;
        this.guard = guard;
        this.rate = rate;
    }

    /** Réaction à OrderConfirmed : une commission par ligne, idempotent. */
    @Transactional
    public void record(OrderConfirmedEvent event) {
        if (!guard.firstTime(event.eventId())) {
            log.info("Doublon ignoré OrderConfirmed eventId={}", event.eventId());
            return;
        }
        Long orderId = event.payload().orderId();
        if (commissions.existsByOrderId(orderId)) {
            log.info("Commissions déjà calculées pour la commande {} : ignoré", orderId);
            return;
        }
        for (OrderConfirmedEvent.Line l : event.payload().lines()) {
            BigDecimal gross = l.unitPrice().multiply(BigDecimal.valueOf(l.quantity())).setScale(2, RoundingMode.HALF_UP);
            BigDecimal commission = gross.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            commissions.save(new Commission(orderId, l.productId(), l.vendorId(), gross, commission, gross.subtract(commission)));
        }
        log.info("Commissions enregistrées pour la commande {} ({} lignes)", orderId, event.payload().lines().size());
    }

    @Transactional(readOnly = true)
    public List<CommissionResponse> list(Long vendorId) {
        List<Commission> all = vendorId == null ? commissions.findAll() : commissions.findByVendorIdOrderById(vendorId);
        return all.stream().map(c -> new CommissionResponse(c.getId(), c.getOrderId(), c.getProductId(), c.getVendorId(),
                c.getGrossAmount(), c.getCommissionAmount(), c.getNetAmount(), c.getPayoutId())).toList();
    }
}
