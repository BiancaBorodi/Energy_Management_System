package com.example.devicemanagement.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE_NAME = "sync-exchange";
    public static final String QUEUE_USER_SYNC = "user-sync-queue";

    @Bean
    public Queue userSyncQueue() {
        return new Queue(QUEUE_USER_SYNC, true);
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Binding binding(Queue userSyncQueue, TopicExchange exchange) {
        return BindingBuilder.bind(userSyncQueue).to(exchange).with("user.#");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}