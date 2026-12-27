package com.markethub.payout.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

/** Commission d'une ligne de vente : calculée à chaque vente, reversée au vendeur lors du prochain lot. */
@Entity
@Table(name = "commissions", indexes = {
        @Index(name = "idx_commission_order", columnList = "order_id"),
        @Index(name = "idx_commission_payout", columnList = "payout_id")})
public class Commission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    @Column(nullable = false)
    private Long productId;
    @Column(nullable = false)
    private Long vendorId;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal grossAmount;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal commissionAmount;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal netAmount;
    /** Null tant que la commission n'a pas été incluse dans un reversement. */
    @Column(name = "payout_id")
    private Long payoutId;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Commission() { }

    public Commission(Long orderId, Long productId, Long vendorId,
                      BigDecimal grossAmount, BigDecimal commissionAmount, BigDecimal netAmount) {
        this.orderId = orderId;
        this.productId = productId;
        this.vendorId = vendorId;
        this.grossAmount = grossAmount;
        this.commissionAmount = commissionAmount;
        this.netAmount = netAmount;
    }

    public void attachTo(Long payoutId) { this.payoutId = payoutId; }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public Long getProductId() { return productId; }
    public Long getVendorId() { return vendorId; }
    public BigDecimal getGrossAmount() { return grossAmount; }
    public BigDecimal getCommissionAmount() { return commissionAmount; }
    public BigDecimal getNetAmount() { return netAmount; }
    public Long getPayoutId() { return payoutId; }
    public Instant getCreatedAt() { return createdAt; }
}
