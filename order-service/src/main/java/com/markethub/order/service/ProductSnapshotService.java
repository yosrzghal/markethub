package com.markethub.order.service;

import com.markethub.order.domain.ProductSnapshot;
import com.markethub.order.messaging.ProductPublishedEvent;
import com.markethub.order.repository.ProductSnapshotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductSnapshotService {
    private static final Logger log = LoggerFactory.getLogger(ProductSnapshotService.class);
    private final ProductSnapshotRepository snapshots;
    private final IdempotencyGuard guard;

    public ProductSnapshotService(ProductSnapshotRepository snapshots, IdempotencyGuard guard) {
        this.snapshots = snapshots;
        this.guard = guard;
    }

    /** Réaction à ProductPublished : (re)crée la réplique locale du produit. */
    @Transactional
    public void apply(ProductPublishedEvent event) {
        if (!guard.firstTime(event.eventId())) {
            log.info("Doublon ignoré ProductPublished eventId={}", event.eventId());
            return;
        }
        var p = event.payload();
        snapshots.save(new ProductSnapshot(p.productId(), p.vendorId(), p.name(), p.price()));
        log.info("Réplique produit enregistrée productId={}", p.productId());
    }
}
