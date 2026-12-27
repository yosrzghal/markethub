package com.markethub.inventory.domain;

import jakarta.persistence.*;
import java.time.Instant;

/** Journal des eventId déjà traités : base de l'idempotence des consommateurs. */
@Entity
@Table(name = "processed_events")
public class ProcessedEvent {
    @Id
    @Column(length = 64)
    private String eventId;
    @Column(nullable = false)
    private Instant processedAt = Instant.now();

    protected ProcessedEvent() { }

    public ProcessedEvent(String eventId) {
        this.eventId = eventId;
    }

    public String getEventId() { return eventId; }
}
