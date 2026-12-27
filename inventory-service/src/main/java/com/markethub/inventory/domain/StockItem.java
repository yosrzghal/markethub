package com.markethub.inventory.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "stock_items")
public class StockItem {
    @Id
    private Long productId;
    @Column(nullable = false)
    private int quantity;

    protected StockItem() { }

    public StockItem(Long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }

    public void remove(int n) {
        if (n > quantity) throw new IllegalStateException("Stock négatif interdit");
        this.quantity -= n;
    }

    public void add(int n) { this.quantity += n; }
}
