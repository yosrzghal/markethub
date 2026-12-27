package com.markethub.payout.config;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Topologie vue par payout-service : consomme order.confirmed, publie payout.scheduled. */
@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "market.events";
    public static final String DLX = "market.dlx";
    public static final String Q_ORDER_CONFIRMED = "payout.order-confirmed";

    @Bean
    TopicExchange eventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    @Bean
    Queue orderConfirmedQueue() {
        return QueueBuilder.durable(Q_ORDER_CONFIRMED)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", Q_ORDER_CONFIRMED)
                .build();
    }

    @Bean
    Queue orderConfirmedDlq() {
        return QueueBuilder.durable(Q_ORDER_CONFIRMED + ".dlq").build();
    }

    @Bean
    Binding orderConfirmedBinding() {
        return BindingBuilder.bind(orderConfirmedQueue()).to(eventsExchange()).with("order.confirmed");
    }

    @Bean
    Binding orderConfirmedDlqBinding() {
        return BindingBuilder.bind(orderConfirmedDlq()).to(deadLetterExchange()).with(Q_ORDER_CONFIRMED);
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
