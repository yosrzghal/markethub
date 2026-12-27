package com.markethub.order.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Réplique locale (en lecture) d'un produit du catalogue, alimentée par ProductPublished.
 * order-service n'appelle jamais catalog-service : une panne du catalogue n'empêche pas de commander.
 */
@Entity
@Table(name = "product_snapshots")
public class ProductSnapshot {
    @Id
    private Long productId;
    @Column(nullable = false)
    private Long vendorId;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    protected ProductSnapshot() { }

    public ProductSnapshot(Long productId, Long vendorId, String name, BigDecimal price) {
        this.productId = productId;
        this.vendorId = vendorId;
        this.name = name;
        this.price = price;
    }

    public Long getProductId() { return productId; }
    public Long getVendorId() { return vendorId; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
}
