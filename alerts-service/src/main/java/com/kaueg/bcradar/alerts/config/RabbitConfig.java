package com.kaueg.bcradar.alerts.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "bcradar.events";
    public static final String QUEUE = "alerts.indicator-updated";
    public static final String ROUTING_KEY = "indicator.updated";

    @Bean
    public TopicExchange eventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue alertsQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding binding(Queue alertsQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(alertsQueue).to(eventsExchange).with(ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
