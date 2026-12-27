package com.markethub.payout.service;

import com.markethub.payout.domain.ProcessedEvent;
import com.markethub.payout.repository.ProcessedEventRepository;
import org.springframework.stereotype.Component;

/** Détection des doublons, à appeler DANS la transaction de traitement. */
@Component
public class IdempotencyGuard {
    private final ProcessedEventRepository repository;

    public IdempotencyGuard(ProcessedEventRepository repository) {
        this.repository = repository;
    }

    /** @return true si l'événement est nouveau (et le marque traité), false si c'est un doublon. */
    public boolean firstTime(String eventId) {
        if (repository.existsById(eventId)) {
            return false;
        }
        repository.save(new ProcessedEvent(eventId));
        return true;
    }
}
