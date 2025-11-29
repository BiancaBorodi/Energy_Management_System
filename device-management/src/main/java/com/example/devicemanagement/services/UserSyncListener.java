package com.example.devicemanagement.services;

import com.example.devicemanagement.config.RabbitConfig;
import com.example.devicemanagement.entities.ValidUser;
import com.example.devicemanagement.repositories.ValidUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserSyncListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserSyncListener.class);
    private final ValidUserRepository validUserRepository;

    public UserSyncListener(ValidUserRepository validUserRepository) {
        this.validUserRepository = validUserRepository;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_USER_SYNC)
    public void syncUser(UUID userId, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String key) {
        LOGGER.info("Received Sync Event: {} for User: {}", key, userId);

        try {
            if ("user.created".equals(key)) {
                if (!validUserRepository.existsById(userId)) {
                    validUserRepository.save(new ValidUser(userId));
                    LOGGER.info("Synced: User {} added to local database.", userId);
                }
            } else if ("user.deleted".equals(key)) {
                if (validUserRepository.existsById(userId)) {
                    validUserRepository.deleteById(userId);
                    LOGGER.info("Synced: User {} removed from local database.", userId);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error processing sync event", e);
        }
    }
}