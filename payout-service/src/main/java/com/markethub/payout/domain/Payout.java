package com.markethub.payout.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payouts")
public class Payout {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long vendorId;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal grossAmount;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal commissionAmount;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal netAmount;
    @Column(nullable = false, length = 20)
    private String status = "SCHEDULED";
    @Column(nullable = false)
    private Instant scheduledAt = Instant.now();

    protected Payout() { }

    public Payout(Long vendorId, BigDecimal grossAmount, BigDecimal commissionAmount, BigDecimal netAmount) {
        this.vendorId = vendorId;
        this.grossAmount = grossAmount;
        this.commissionAmount = commissionAmount;
        this.netAmount = netAmount;
    }

    public Long getId() { return id; }
    public Long getVendorId() { return vendorId; }
    public BigDecimal getGrossAmount() { return grossAmount; }
    public BigDecimal getCommissionAmount() { return commissionAmount; }
    public BigDecimal getNetAmount() { return netAmount; }
    public String getStatus() { return status; }
    public Instant getScheduledAt() { return scheduledAt; }
}
