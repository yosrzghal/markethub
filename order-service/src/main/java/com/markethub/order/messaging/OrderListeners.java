package com.markethub.order.messaging;

import com.markethub.order.config.RabbitConfig;
import com.markethub.order.service.OrderService;
import com.markethub.order.service.ProductSnapshotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderListeners {
    private static final Logger log = LoggerFactory.getLogger(OrderListeners.class);
    private final ProductSnapshotService snapshots;
    private final OrderService orders;

    public OrderListeners(ProductSnapshotService snapshots, OrderService orders) {
        this.snapshots = snapshots;
        this.orders = orders;
    }

    @RabbitListener(queues = RabbitConfig.Q_PRODUCT_PUBLISHED)
    public void onProductPublished(ProductPublishedEvent event) {
        log.info("Reçu ProductPublished eventId={} productId={}", event.eventId(), event.payload().productId());
        snapshots.apply(event);
    }

    @RabbitListener(queues = RabbitConfig.Q_STOCK_RESERVED)
    public void onStockReserved(StockReservedEvent event) {
        log.info("Reçu StockReserved eventId={} orderId={}", event.eventId(), event.payload().orderId());
        orders.confirm(event);
    }

    @RabbitListener(queues = RabbitConfig.Q_STOCK_REJECTED)
    public void onStockRejected(StockRejectedEvent event) {
        log.info("Reçu StockRejected eventId={} orderId={}", event.eventId(), event.payload().orderId());
        orders.reject(event);
    }
}
