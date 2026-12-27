package com.markethub.order.service;

import com.markethub.order.domain.CustomerOrder;
import com.markethub.order.domain.OrderLine;
import com.markethub.order.domain.OrderStatus;
import com.markethub.order.domain.ProductSnapshot;
import com.markethub.order.dto.OrderRequest;
import com.markethub.order.dto.OrderResponse;
import com.markethub.order.exception.OrderNotFoundException;
import com.markethub.order.exception.ProductUnknownException;
import com.markethub.order.messaging.*;
import com.markethub.order.repository.CustomerOrderRepository;
import com.markethub.order.repository.ProductSnapshotRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final CustomerOrderRepository orders;
    private final ProductSnapshotRepository snapshots;
    private final IdempotencyGuard guard;
    private final EventPublisher events;

    public OrderService(CustomerOrderRepository orders, ProductSnapshotRepository snapshots,
                        IdempotencyGuard guard, EventPublisher events) {
        this.orders = orders;
        this.snapshots = snapshots;
        this.guard = guard;
        this.events = events;
    }

    /** Appel synchrone (REST) : enregistre la commande PENDING puis publie OrderPlaced. */
    @Transactional
    public OrderResponse place(OrderRequest req) {
        CustomerOrder order = new CustomerOrder(req.customerId());
        for (OrderRequest.Line l : req.lines()) {
            ProductSnapshot p = snapshots.findById(l.productId())
                    .orElseThrow(() -> new ProductUnknownException(l.productId()));
            order.addLine(new OrderLine(p.getProductId(), p.getVendorId(), p.getName(), l.quantity(), p.getPrice()));
        }
        orders.save(order);
        List<OrderPlacedPayload.Line> lines = order.getLines().stream()
                .map(l -> new OrderPlacedPayload.Line(l.getProductId(), l.getVendorId(), l.getQuantity(), l.getUnitPrice()))
                .toList();
        events.publish("OrderPlaced", "order.placed",
                new OrderPlacedPayload(order.getId(), order.getCustomerId(), order.getTotalAmount(), lines));
        return toResponse(order);
    }

    /** Réaction à StockReserved : la commande est confirmée, la vente est acquise (OrderConfirmed). */
    @Transactional
    public void confirm(StockReservedEvent event) {
        if (!guard.firstTime(event.eventId())) {
            log.info("Doublon ignoré StockReserved eventId={}", event.eventId());
            return;
        }
        Long orderId = event.payload().orderId();
        CustomerOrder order = orders.findWithLines(orderId).orElse(null);
        if (order == null) {
            log.warn("StockReserved pour une commande inconnue {} : ignoré", orderId);
            return;
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            log.info("Commande {} déjà {} : StockReserved ignoré", orderId, order.getStatus());
            return;
        }
        order.confirm();
        List<OrderConfirmedPayload.Line> lines = order.getLines().stream()
                .map(l -> new OrderConfirmedPayload.Line(l.getProductId(), l.getVendorId(), l.getQuantity(), l.getUnitPrice()))
                .toList();
        events.publish("OrderConfirmed", "order.confirmed",
                new OrderConfirmedPayload(order.getId(), order.getCustomerId(), order.getTotalAmount(), lines));
        log.info("Commande {} confirmée", orderId);
    }

    /** Réaction à StockRejected : la commande est rejetée avec la raison. */
    @Transactional
    public void reject(StockRejectedEvent event) {
        if (!guard.firstTime(event.eventId())) {
            log.info("Doublon ignoré StockRejected eventId={}", event.eventId());
            return;
        }
        Long orderId = event.payload().orderId();
        CustomerOrder order = orders.findById(orderId).orElse(null);
        if (order == null) {
            log.warn("StockRejected pour une commande inconnue {} : ignoré", orderId);
            return;
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            log.info("Commande {} déjà {} : StockRejected ignoré", orderId, order.getStatus());
            return;
        }
        order.reject(event.payload().reason());
        log.info("Commande {} rejetée : {}", orderId, event.payload().reason());
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id) {
        return orders.findWithLines(id).map(this::toResponse).orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> list() {
        return orders.findAllWithLines().stream().map(this::toResponse).toList();
    }

    private OrderResponse toResponse(CustomerOrder o) {
        List<OrderResponse.Line> lines = o.getLines().stream()
                .map(l -> new OrderResponse.Line(l.getProductId(), l.getVendorId(), l.getProductName(),
                        l.getQuantity(), l.getUnitPrice()))
                .toList();
        Map<Long, BigDecimal> perVendor = new LinkedHashMap<>();
        o.getLines().forEach(l -> perVendor.merge(l.getVendorId(),
                l.getUnitPrice().multiply(BigDecimal.valueOf(l.getQuantity())), BigDecimal::add));
        List<OrderResponse.VendorTotal> totals = perVendor.entrySet().stream()
                .map(e -> new OrderResponse.VendorTotal(e.getKey(), e.getValue())).toList();
        return new OrderResponse(o.getId(), o.getCustomerId(), o.getStatus().name(), o.getRejectionReason(),
                o.getTotalAmount(), o.getCreatedAt(), lines, totals);
    }
}
