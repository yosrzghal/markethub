package com.markethub.inventory.service;

import com.markethub.inventory.domain.Reservation;
import com.markethub.inventory.domain.ReservationStatus;
import com.markethub.inventory.domain.StockItem;
import com.markethub.inventory.dto.ReservationResponse;
import com.markethub.inventory.exception.NotFoundException;
import com.markethub.inventory.messaging.EventPublisher;
import com.markethub.inventory.messaging.OrderPlacedEvent;
import com.markethub.inventory.messaging.StockRejectedPayload;
import com.markethub.inventory.messaging.StockReservedPayload;
import com.markethub.inventory.repository.ReservationRepository;
import com.markethub.inventory.repository.StockItemRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Règle de gestion centrale du service : réserver TOUTES les lignes d'une commande ou aucune
 * (commande multi-vendeurs, tout ou rien), sans jamais rendre un stock négatif.
 */
@Service
public class ReservationService {
    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final StockItemRepository stocks;
    private final ReservationRepository reservations;
    private final IdempotencyGuard guard;
    private final EventPublisher events;
    private final String poisonCustomer;

    public ReservationService(StockItemRepository stocks, ReservationRepository reservations,
                              IdempotencyGuard guard, EventPublisher events,
                              @Value("${markethub.demo.poison-customer:}") String poisonCustomer) {
        this.stocks = stocks;
        this.reservations = reservations;
        this.guard = guard;
        this.events = events;
        this.poisonCustomer = poisonCustomer;
    }

    @Transactional
    public void reserve(OrderPlacedEvent event) {
        if (!guard.firstTime(event.eventId())) {
            log.info("Doublon ignoré OrderPlaced eventId={}", event.eventId());
            return;
        }
        var order = event.payload();
        if (reservations.existsByOrderId(order.orderId())) {
            log.info("Commande {} déjà traitée (autre eventId) : ignorée", order.orderId());
            return;
        }
        if (!poisonCustomer.isBlank() && poisonCustomer.equals(order.customerId())) {
            // Échec technique volontaire (démo du scénario 3) : transaction annulée, retry puis DLQ.
            throw new IllegalStateException("Message empoisonné (démo) pour le client " + order.customerId());
        }

        // Quantité totale demandée par produit (une commande peut répéter un produit).
        Map<Long, Integer> needed = new TreeMap<>();
        order.lines().forEach(l -> needed.merge(l.productId(), l.quantity(), Integer::sum));

        Map<Long, StockItem> byId = new HashMap<>();
        stocks.lockAllByIds(needed.keySet()).forEach(s -> byId.put(s.getProductId(), s));

        String reason = null;
        for (Map.Entry<Long, Integer> e : needed.entrySet()) {
            StockItem item = byId.get(e.getKey());
            if (item == null) {
                reason = "Produit inconnu de l'inventaire : " + e.getKey();
                break;
            }
            if (item.getQuantity() < e.getValue()) {
                reason = "Stock insuffisant pour le produit " + e.getKey()
                        + " (demandé " + e.getValue() + ", disponible " + item.getQuantity() + ")";
                break;
            }
        }

        if (reason == null) {
            needed.forEach((productId, qty) -> byId.get(productId).remove(qty));
            reservations.save(new Reservation(order.orderId(), ReservationStatus.RESERVED, null));
            events.publish("StockReserved", "stock.reserved", new StockReservedPayload(order.orderId()));
            log.info("Stock réservé pour la commande {}", order.orderId());
        } else {
            reservations.save(new Reservation(order.orderId(), ReservationStatus.REJECTED, reason));
            events.publish("StockRejected", "stock.rejected", new StockRejectedPayload(order.orderId(), reason));
            log.info("Réservation refusée pour la commande {} : {}", order.orderId(), reason);
        }
    }

    @Transactional(readOnly = true)
    public ReservationResponse get(Long orderId) {
        return reservations.findByOrderId(orderId)
                .map(r -> new ReservationResponse(r.getOrderId(), r.getStatus().name(), r.getReason()))
                .orElseThrow(() -> new NotFoundException("Aucune réservation pour la commande " + orderId));
    }
}
