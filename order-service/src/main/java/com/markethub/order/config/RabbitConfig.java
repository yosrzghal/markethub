package com.markethub.order.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topologie vue par order-service. Consomme : product.published (réplique locale des produits),
 * stock.reserved, stock.rejected. Une queue durable + une DLQ par type d'événement consommé.
 */
@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "market.events";
    public static final String DLX = "market.dlx";

    public static final String Q_PRODUCT_PUBLISHED = "order.product-published";
    public static final String Q_STOCK_RESERVED = "order.stock-reserved";
    public static final String Q_STOCK_REJECTED = "order.stock-rejected";

    @Bean
    TopicExchange eventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    @Bean
    Declarables orderTopology() {
        return new Declarables(
                queueWithDlx(Q_PRODUCT_PUBLISHED), dlq(Q_PRODUCT_PUBLISHED),
                queueWithDlx(Q_STOCK_RESERVED), dlq(Q_STOCK_RESERVED),
                queueWithDlx(Q_STOCK_REJECTED), dlq(Q_STOCK_REJECTED),
                bind(Q_PRODUCT_PUBLISHED, "product.published"),
                bind(Q_STOCK_RESERVED, "stock.reserved"),
                bind(Q_STOCK_REJECTED, "stock.rejected"),
                dlqBind(Q_PRODUCT_PUBLISHED), dlqBind(Q_STOCK_RESERVED), dlqBind(Q_STOCK_REJECTED));
    }

    private static Queue queueWithDlx(String name) {
        return QueueBuilder.durable(name)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", name)
                .build();
    }

    private static Queue dlq(String name) {
        return QueueBuilder.durable(name + ".dlq").build();
    }

    private Binding bind(String queue, String routingKey) {
        return new Binding(queue, Binding.DestinationType.QUEUE, EXCHANGE, routingKey, null);
    }

    private Binding dlqBind(String queue) {
        return new Binding(queue + ".dlq", Binding.DestinationType.QUEUE, DLX, queue, null);
    }

    @Bean
    MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
