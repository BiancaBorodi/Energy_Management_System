package com.example.websocket.dtos;

import java.util.UUID;

public class ChatMessageDTO {
    private UUID userId;
    private String message;
    private String sender;

    public ChatMessageDTO() {}

    public ChatMessageDTO(UUID userId, String message, String sender) {
        this.userId = userId;
        this.message = message;
        this.sender = sender;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
}