package com.example.monitoringservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.support.converter.SimpleMessageConverter;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE_NAME = "sync-exchange";
    public static final String QUEUE_DEVICE_SYNC = "device-sync-queue";
    public static final String QUEUE_SENSOR = "sensor-queue";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue deviceSyncQueue() {
        return new Queue(QUEUE_DEVICE_SYNC, true);
    }

    @Bean
    public Queue sensorQueue() {
        return new Queue(QUEUE_SENSOR, true);
    }

    @Bean
    public Binding bindingDevice(Queue deviceSyncQueue, TopicExchange exchange) {
        return BindingBuilder.bind(deviceSyncQueue).to(exchange).with("device.#");
    }

    @Bean
    public MessageConverter producerJackson2MessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean(name = "mySimpleFactory")
    public SimpleRabbitListenerContainerFactory mySimpleFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(new SimpleMessageConverter());
        return factory;
    }
}