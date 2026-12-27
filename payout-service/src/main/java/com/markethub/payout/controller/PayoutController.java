package com.markethub.payout.controller;

import com.markethub.payout.dto.CommissionResponse;
import com.markethub.payout.dto.PayoutResponse;
import com.markethub.payout.service.CommissionService;
import com.markethub.payout.service.PayoutService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PayoutController {
    private final CommissionService commissions;
    private final PayoutService payouts;

    public PayoutController(CommissionService commissions, PayoutService payouts) {
        this.commissions = commissions;
        this.payouts = payouts;
    }

    @GetMapping("/commissions")
    public List<CommissionResponse> commissions(@RequestParam(required = false) Long vendorId) {
        return commissions.list(vendorId);
    }

    /** Lance le lot de reversement maintenant (en production : cron hebdomadaire). */
    @PostMapping("/payouts/run")
    @ResponseStatus(HttpStatus.CREATED)
    public List<PayoutResponse> run() {
        return payouts.scheduleWeeklyPayouts();
    }

    @GetMapping("/payouts")
    public List<PayoutResponse> payouts() {
        return payouts.list();
    }

    @GetMapping("/payouts/{id}")
    public PayoutResponse payout(@PathVariable Long id) {
        return payouts.get(id);
    }
}
