package com.example.websocket.controllers;

import com.example.websocket.dtos.ChatMessageDTO;
import com.example.websocket.services.ChatService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;
import java.util.UUID;

@Controller
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;

    public ChatController(SimpMessagingTemplate messagingTemplate, ChatService chatService) {
        this.messagingTemplate = messagingTemplate;
        this.chatService = chatService;
    }

    @MessageMapping("/chat")
    public void processAiMessage(@Payload ChatMessageDTO incomingMessage, SimpMessageHeaderAccessor headerAccessor) {
        String senderId = getUserIdFromSession(headerAccessor);
        incomingMessage.setUserId(UUID.fromString(senderId));
        incomingMessage.setSender("user");

        String aiResponseText = chatService.processMessage(incomingMessage.getMessage());

        ChatMessageDTO aiResponse = new ChatMessageDTO(
                UUID.fromString(senderId),
                aiResponseText,
                "system"
        );

        messagingTemplate.convertAndSend("/topic/user/" + senderId + "/chat", aiResponse);
    }

    @MessageMapping("/chat-alive")
    public void processLiveMessage(@Payload ChatMessageDTO incomingMessage, SimpMessageHeaderAccessor headerAccessor) {
        String senderId = getUserIdFromSession(headerAccessor);
        incomingMessage.setUserId(UUID.fromString(senderId));
        incomingMessage.setSender("user");

        messagingTemplate.convertAndSend("/topic/admin", incomingMessage);
    }

    @MessageMapping("/admin-reply")
    public void processAdminReply(@Payload ChatMessageDTO incomingMessage, SimpMessageHeaderAccessor headerAccessor) {
        String role = (String) headerAccessor.getSessionAttributes().get("role");
        if (!"ROLE_ADMIN".equals(role)) return;

        incomingMessage.setSender("admin");

        messagingTemplate.convertAndSend(
                "/topic/user/" + incomingMessage.getUserId() + "/chat",
                incomingMessage
        );
    }

    private String getUserIdFromSession(SimpMessageHeaderAccessor headerAccessor) {
        return (String) headerAccessor.getSessionAttributes().get("userId");
    }
}