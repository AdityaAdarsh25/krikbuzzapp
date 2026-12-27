package com.example.AIOpen.Krikbuzz.chat.service;


import com.example.AIOpen.Krikbuzz.auth.entity.User;
import com.example.AIOpen.Krikbuzz.chat.dto.ChatResponse;
import com.example.AIOpen.Krikbuzz.chat.entity.ChatMessage;
import com.example.AIOpen.Krikbuzz.chat.repository.ChatMessageRepository;
import com.example.AIOpen.Krikbuzz.match.websocket.BallWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@RequiredArgsConstructor
@Service
public class ChatService {
    private final ChatMessageRepository chatRepository;
    private final ChatRateLimiter rateLimiter;
    private final ModerationService moderationService;
    private final BallWebSocketHandler handler;
    public ChatResponse post(User user, String matchId, String rawText){
        String text = rawText.trim();
        if (!rateLimiter.tryAcquire(user.getId())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Max 5 messages per 10 seconds");
        }
        if (moderationService.isAbusive(text)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Message blocked by moderation");
        }
        ChatMessage m = new ChatMessage();
        m.setMatchId(matchId);
        m.setUserId(user.getId());
        m.setUserName(user.getName());
        m.setText(text);
        m.setCreatedAt(Instant.now());
        ChatResponse out = ChatResponse.from(chatRepository.save(m));
        handler.broadcastChat(matchId, out);
        return out;

    }
    public List<ChatResponse> recent(String matchId) {
        List<ChatMessage> list = new ArrayList<>(chatRepository.findTop50ByMatchIdOrderByIdDesc(matchId));
        Collections.reverse(list);
        return list.stream().map(ChatResponse::from).toList();
    }
}
