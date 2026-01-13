package com.example.websocket.services;

import com.example.websocket.dtos.NotificationDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationListener.class);
    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;
    private final Map<String, NotificationDTO> pendingNotifications = new ConcurrentHashMap<>();

    public NotificationListener(SimpMessagingTemplate messagingTemplate, ObjectMapper objectMapper) {
        this.messagingTemplate = messagingTemplate;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "notification-queue", containerFactory = "wsSimpleFactory")
    public void handleNotification(Message message) {
        try {
            String jsonBody = new String(message.getBody());

            if (jsonBody.startsWith("\"") && jsonBody.endsWith("\"")) {
                jsonBody = jsonBody.substring(1, jsonBody.length() - 1).replace("\\\"", "\"");
            }

            NotificationDTO notification = objectMapper.readValue(jsonBody, NotificationDTO.class);
            String userId = notification.getUserId().toString();

            LOGGER.info("Received Alert for User: {}", userId);

            pendingNotifications.put(userId, notification);

            messagingTemplate.convertAndSend("/topic/user/" + userId, notification);

        } catch (Exception e) {
            LOGGER.error("Failed to process notification", e);
        }
    }

    @EventListener
    public void handleSessionSubscribeEvent(SessionSubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = headerAccessor.getDestination();

        if (destination != null && destination.startsWith("/topic/user/")) {
            String userId = destination.substring("/topic/user/".length());

            if (pendingNotifications.containsKey(userId)) {
                LOGGER.info("User {} connected. Sending missed alert from memory.", userId);

                NotificationDTO missedNotification = pendingNotifications.get(userId);

                messagingTemplate.convertAndSend("/topic/user/" + userId, missedNotification);
            }
        }
    }
}