package com.example.AIOpen.Krikbuzz.match.controller;


import com.example.AIOpen.Krikbuzz.match.dto.BallResponse;
import com.example.AIOpen.Krikbuzz.match.dto.Scoreboard;
import com.example.AIOpen.Krikbuzz.match.entity.Ball;
import com.example.AIOpen.Krikbuzz.match.entity.Match;
import com.example.AIOpen.Krikbuzz.match.repository.BallRepository;
import com.example.AIOpen.Krikbuzz.match.repository.MatchRepository;
import com.example.AIOpen.Krikbuzz.match.service.ScoreboardService;
import com.example.AIOpen.Krikbuzz.match.service.SimulatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final ScoreboardService scoreboardService;
    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final SimulatorService simulatorService;

    @GetMapping("/{id}/balls")
    public Map<String, Object> getBallsSince(@PathVariable String id,
                                             @RequestParam(defaultValue = "0") long since,
                                             @RequestParam(required = false) Integer last) {
        if(!matchRepository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found with id: " + id);
        }
        List<Ball> found;
        if (last != null) {
            List<Ball> latest = new ArrayList<>(ballRepository.findTop50ByMatchIdOrderBySeqDesc(id));
            Collections.reverse(latest);
            int n = Math.max(0, Math.min(last, latest.size()));
            found = latest.subList(latest.size() - n, latest.size());
        } else {
            found = ballRepository.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(id, since);
        }
        return Map.of("balls", found.stream().map(BallResponse::from).toList());
    }
    @GetMapping("/{id}/scoreboard")
    public Scoreboard scoreboard(@PathVariable String id) {
        if(!matchRepository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found with id: " + id);
        }
        return scoreboardService.getCurrentScoreboard(id);
    }
    @PostMapping("/{id}/simulate")
    public BallResponse simulate(@PathVariable String id) {
        if(!matchRepository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found with id: " + id);
        }
        return BallResponse.from(simulatorService.bowlnextBall());
    }



}
