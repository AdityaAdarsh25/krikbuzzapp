package com.example.AIOpen.Krikbuzz.chat.dto;

import com.example.AIOpen.Krikbuzz.chat.entity.ChatMessage;

import java.time.Instant;

public record ChatResponse(String type, Long id, Long userId, String name, String text, Instant createdAt) {
    public static ChatResponse from(ChatMessage m) {
        return new ChatResponse("chat", m.getId(), m.getUserId(), m.getUserName(), m.getText(), m.getCreatedAt());
    }
}