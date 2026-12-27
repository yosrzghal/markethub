package com.markethub.inventory.service;

import com.markethub.inventory.domain.ProcessedEvent;
import com.markethub.inventory.repository.ProcessedEventRepository;
import org.springframework.stereotype.Component;

/**
 * Détection des doublons : à appeler DANS la transaction de traitement. L'enregistrement de l'eventId
 * et l'effet métier sont validés (ou annulés) ensemble.
 */
@Component
public class IdempotencyGuard {
    private final ProcessedEventRepository repository;

    public IdempotencyGuard(ProcessedEventRepository repository) {
        this.repository = repository;
    }

    /** @return true si l'événement est nouveau (et le marque comme traité), false si c'est un doublon. */
    public boolean firstTime(String eventId) {
        if (repository.existsById(eventId)) {
            return false;
        }
        repository.save(new ProcessedEvent(eventId));
        return true;
    }
}
