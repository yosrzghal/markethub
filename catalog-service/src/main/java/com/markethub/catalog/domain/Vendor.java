package com.markethub.catalog.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "vendors", uniqueConstraints = @UniqueConstraint(name = "uk_vendor_name", columnNames = "name"))
public class Vendor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 160)
    private String email;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Vendor() { }

    public Vendor(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }
}