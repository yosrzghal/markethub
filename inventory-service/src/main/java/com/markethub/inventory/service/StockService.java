package com.markethub.inventory.service;

import com.markethub.inventory.domain.StockItem;
import com.markethub.inventory.dto.StockResponse;
import com.markethub.inventory.exception.NotFoundException;
import com.markethub.inventory.messaging.ProductPublishedEvent;
import com.markethub.inventory.repository.StockItemRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {
    private static final Logger log = LoggerFactory.getLogger(StockService.class);
    private final StockItemRepository stocks;
    private final IdempotencyGuard guard;

    public StockService(StockItemRepository stocks, IdempotencyGuard guard) {
        this.stocks = stocks;
        this.guard = guard;
    }

    /** Réaction à ProductPublished : crée la ligne de stock (idempotent). */
    @Transactional
    public void initStock(ProductPublishedEvent event) {
        if (!guard.firstTime(event.eventId())) {
            log.info("Doublon ignoré ProductPublished eventId={}", event.eventId());
            return;
        }
        var p = event.payload();
        if (stocks.existsById(p.productId())) {
            log.info("Stock déjà initialisé pour productId={}", p.productId());
            return;
        }
        stocks.save(new StockItem(p.productId(), p.initialStock()));
        log.info("Stock initialisé productId={} quantité={}", p.productId(), p.initialStock());
    }

    @Transactional(readOnly = true)
    public StockResponse get(Long productId) {
        return stocks.findById(productId).map(s -> new StockResponse(s.getProductId(), s.getQuantity()))
                .orElseThrow(() -> new NotFoundException("Stock introuvable pour le produit " + productId));
    }

    @Transactional(readOnly = true)
    public List<StockResponse> list() {
        return stocks.findAll().stream().map(s -> new StockResponse(s.getProductId(), s.getQuantity())).toList();
    }

    @Transactional
    public StockResponse restock(Long productId, int quantity) {
        StockItem item = stocks.lockById(productId)
                .orElseThrow(() -> new NotFoundException("Stock introuvable pour le produit " + productId));
        item.add(quantity);
        return new StockResponse(item.getProductId(), item.getQuantity());
    }
}
