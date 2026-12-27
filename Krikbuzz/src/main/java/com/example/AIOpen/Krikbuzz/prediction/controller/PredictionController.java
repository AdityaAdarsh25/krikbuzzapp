package com.example.AIOpen.Krikbuzz.prediction.controller;

import com.example.AIOpen.Krikbuzz.auth.entity.User;
import com.example.AIOpen.Krikbuzz.match.repository.MatchRepository;
import com.example.AIOpen.Krikbuzz.prediction.dto.LeaderboardEntry;
import com.example.AIOpen.Krikbuzz.prediction.dto.PredictionRequest;
import com.example.AIOpen.Krikbuzz.prediction.dto.PredictionResponse;
import com.example.AIOpen.Krikbuzz.prediction.service.PredictionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/matches/{id}")
public class PredictionController {
    private final PredictionService predictionService;
    private final MatchRepository matchRepository;

    @PostMapping("/predictions")
    @ResponseStatus(HttpStatus.CREATED)
    public PredictionResponse predict(@PathVariable String id,
                                      @AuthenticationPrincipal User user,
                                      @Valid @RequestBody PredictionRequest req) {
        if(!matchRepository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found with id: " + id);
        }
        return predictionService.predict(user, id, req);
    }
    @GetMapping("/leaderboard")
    public List<LeaderboardEntry> leaderboard(@PathVariable String id) {
        if(!matchRepository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found with id: " + id);
        }
        return predictionService.leaderboard(id);
    }
    @GetMapping("/predictions/next")
    public Map<String, Integer> nextOver(@PathVariable String id) {
        if(!matchRepository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found with id: " + id);
        }
        return predictionService.nextOverInfo(id);
    }




}
