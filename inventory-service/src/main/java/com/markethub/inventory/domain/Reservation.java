package com.markethub.inventory.domain;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "reservations", uniqueConstraints = @UniqueConstraint(name = "uk_reservation_order", columnNames = "order_id"))
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;
    @Column(length = 500)
    private String reason;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Reservation() { }

    public Reservation(Long orderId, ReservationStatus status, String reason) {
        this.orderId = orderId;
        this.status = status;
        this.reason = reason;
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public ReservationStatus getStatus() { return status; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
