package com.markethub.catalog.messaging;

import com.markethub.catalog.config.RabbitConfig;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class EventPublisher {
    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public EventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public <T> void publish(String type, String routingKey, T payload) {
        EventEnvelope<T> envelope = new EventEnvelope<>(UUID.randomUUID().toString(), type, 1, Instant.now(), payload);
        Runnable send = () -> {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, routingKey, envelope);
            log.info("Événement publié {} [{}] eventId={}", type, routingKey, envelope.eventId());
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send.run();
                }
            });
        } else {
            send.run();
        }
    }
}
