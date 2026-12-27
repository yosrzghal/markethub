package com.markethub.payout.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Déclenche le reversement hebdomadaire (cron configurable : payout.cron). */
@Component
public class PayoutScheduler {
    private final PayoutService payouts;

    public PayoutScheduler(PayoutService payouts) {
        this.payouts = payouts;
    }

    @Scheduled(cron = "${payout.cron:0 0 3 * * MON}")
    public void weekly() {
        payouts.scheduleWeeklyPayouts();
    }
}
