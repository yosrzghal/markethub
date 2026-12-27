package com.markethub.inventory.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "market.events";
    public static final String DLX = "market.dlx";

    public static final String Q_PRODUCT_PUBLISHED = "inventory.product-published";
    public static final String Q_ORDER_PLACED = "inventory.order-placed";

    @Bean
    TopicExchange eventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    // --- inventory.product-published <- product.published -------------------------------
    @Bean
    Queue productPublishedQueue() {
        return durableWithDlx(Q_PRODUCT_PUBLISHED);
    }

    @Bean
    Queue productPublishedDlq() {
        return QueueBuilder.durable(Q_PRODUCT_PUBLISHED + ".dlq").build();
    }

    @Bean
    Binding productPublishedBinding() {
        return BindingBuilder.bind(productPublishedQueue()).to(eventsExchange()).with("product.published");
    }

    @Bean
    Binding productPublishedDlqBinding() {
        return BindingBuilder.bind(productPublishedDlq()).to(deadLetterExchange()).with(Q_PRODUCT_PUBLISHED);
    }

    // --- inventory.order-placed <- order.placed -----------------------------------------
    @Bean
    Queue orderPlacedQueue() {
        return durableWithDlx(Q_ORDER_PLACED);
    }

    @Bean
    Queue orderPlacedDlq() {
        return QueueBuilder.durable(Q_ORDER_PLACED + ".dlq").build();
    }

    @Bean
    Binding orderPlacedBinding() {
        return BindingBuilder.bind(orderPlacedQueue()).to(eventsExchange()).with("order.placed");
    }

    @Bean
    Binding orderPlacedDlqBinding() {
        return BindingBuilder.bind(orderPlacedDlq()).to(deadLetterExchange()).with(Q_ORDER_PLACED);
    }

    private static Queue durableWithDlx(String name) {
        return QueueBuilder.durable(name)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", name)
                .build();
    }

    @Bean
    MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        // Le type vient de la signature du @RabbitListener, pas de l'en-tête __TypeId__ du producteur :
        // aucune classe partagée entre services.
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
