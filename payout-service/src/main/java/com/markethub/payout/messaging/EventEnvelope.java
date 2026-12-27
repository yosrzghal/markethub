package com.markethub.payout.messaging;

import java.time.Instant;

public record EventEnvelope<T>(String eventId, String type, int version, Instant occurredAt, T payload) {
}
