package com.markethub.payout.messaging;

import com.markethub.payout.config.RabbitConfig;
import com.markethub.payout.service.CommissionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PayoutListeners {
    private static final Logger log = LoggerFactory.getLogger(PayoutListeners.class);
    private final CommissionService commissions;

    public PayoutListeners(CommissionService commissions) {
        this.commissions = commissions;
    }

    @RabbitListener(queues = RabbitConfig.Q_ORDER_CONFIRMED)
    public void onOrderConfirmed(OrderConfirmedEvent event) {
        log.info("Reçu OrderConfirmed eventId={} orderId={}", event.eventId(), event.payload().orderId());
        commissions.record(event);
    }
}
