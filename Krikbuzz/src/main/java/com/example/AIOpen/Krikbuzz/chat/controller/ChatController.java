package com.example.AIOpen.Krikbuzz.chat.controller;

import com.example.AIOpen.Krikbuzz.auth.entity.User;
import com.example.AIOpen.Krikbuzz.chat.dto.ChatRequest;
import com.example.AIOpen.Krikbuzz.chat.dto.ChatResponse;
import com.example.AIOpen.Krikbuzz.chat.service.ChatService;
import com.example.AIOpen.Krikbuzz.match.repository.MatchRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/matches/{id}/chat")
public class ChatController {
    private final ChatService chatService;
    private final MatchRepository matchRepository;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatResponse send(@PathVariable String id,
                             @AuthenticationPrincipal User user,
                             @Valid @RequestBody ChatRequest req) {
        if (!matchRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found");
        }
        return chatService.post(user, id, req.getText());
    }

    @GetMapping
    public List<ChatResponse> ChatHistory(@PathVariable String id) {
        if (!matchRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found");
        }
        return chatService.recent(id);
    }


}
