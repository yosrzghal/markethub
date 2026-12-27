package com.markethub.inventory.messaging;

import com.markethub.inventory.config.RabbitConfig;
import com.markethub.inventory.service.ReservationService;
import com.markethub.inventory.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consommateurs d'inventory-service. Le message est acquitté (ack) quand la méthode retourne ;
 * une exception déclenche les 3 tentatives puis l'envoi en dead-letter queue.
 */
@Component
public class InventoryListeners {
    private static final Logger log = LoggerFactory.getLogger(InventoryListeners.class);
    private final StockService stocks;
    private final ReservationService reservations;

    public InventoryListeners(StockService stocks, ReservationService reservations) {
        this.stocks = stocks;
        this.reservations = reservations;
    }

    @RabbitListener(queues = RabbitConfig.Q_PRODUCT_PUBLISHED)
    public void onProductPublished(ProductPublishedEvent event) {
        log.info("Reçu ProductPublished eventId={} productId={}", event.eventId(), event.payload().productId());
        stocks.initStock(event);
    }

    @RabbitListener(queues = RabbitConfig.Q_ORDER_PLACED)
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("Reçu OrderPlaced eventId={} orderId={}", event.eventId(), event.payload().orderId());
        reservations.reserve(event);
    }

}
