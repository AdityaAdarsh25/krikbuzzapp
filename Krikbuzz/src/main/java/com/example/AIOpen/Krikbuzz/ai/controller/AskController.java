package com.example.AIOpen.Krikbuzz.ai.controller;

import com.example.AIOpen.Krikbuzz.ai.service.AskService;
import com.example.AIOpen.Krikbuzz.match.repository.MatchRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/matches/{id}/ask")
@RequiredArgsConstructor
public class AskController {

    private final AskService askService;
    private final MatchRepository matchRepository;

    public record AskRequest(@NotBlank @Size(max = 300) String question) {}

    @PostMapping
    public Map<String, String> ask(@PathVariable String id, @Valid @RequestBody AskRequest req) {
        if (!matchRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found");
        }
        return Map.of("answer", askService.ask(id, req.question().trim()));
    }
}
