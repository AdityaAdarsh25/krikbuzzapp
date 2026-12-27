package com.example.AIOpen.Krikbuzz.prediction.service;


import com.example.AIOpen.Krikbuzz.ai.service.LlmService;
import com.example.AIOpen.Krikbuzz.auth.entity.User;
import com.example.AIOpen.Krikbuzz.auth.repository.UserRepository;
import com.example.AIOpen.Krikbuzz.match.dto.Scoreboard;
import com.example.AIOpen.Krikbuzz.match.entity.Ball;
import com.example.AIOpen.Krikbuzz.match.repository.BallRepository;
import com.example.AIOpen.Krikbuzz.match.service.ScoreboardService;
import com.example.AIOpen.Krikbuzz.match.service.SimulatorService;
import com.example.AIOpen.Krikbuzz.prediction.Repository.PredictionRepository;
import com.example.AIOpen.Krikbuzz.prediction.dto.LeaderboardEntry;
import com.example.AIOpen.Krikbuzz.prediction.dto.PredictionRequest;
import com.example.AIOpen.Krikbuzz.prediction.dto.PredictionResponse;
import com.example.AIOpen.Krikbuzz.prediction.entity.Prediction;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Score;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PredictionService {
    private static final List<String> BUCKET=List.of("0-5","6-10","11+");
    private final BallRepository ballRepository;
    private final PredictionRepository predictionRepository;
    private final UserRepository userRepository;
    private final ScoreboardService scoreboardService;

    private record Target(int cycle,int innings,int over){}
    public PredictionResponse predict(User user, String matchId, PredictionRequest req){
        if(!BUCKET.contains(req.getBucket())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"bucket must be within the defined range");
        }
        Optional<Ball> last=ballRepository.findTopByMatchIdOrderBySeqDesc(matchId);
        Target next=nextOver(matchId,last);
        if (req.getInnings() != next.innings() || req.getOver() != next.over()) {
            boolean alreadyStarted = last.isPresent()
                    && last.get().getCycle() == next.cycle()
                    && (req.getInnings() < last.get().getInnings()
                    || (req.getInnings() == last.get().getInnings()
                    && req.getOver() <= last.get().getOverNo()));
            if (alreadyStarted) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That over has already started");
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can only predict the next over");
        }
        Prediction p = new Prediction();
        p.setUserId(user.getId());
        p.setMatchId(matchId);
        p.setCycle(next.cycle());
        p.setInnings(next.innings());
        p.setOverNo(next.over());
        p.setBucket(req.getBucket());
        p.setCreatedAt(Instant.now());
        try {
            predictionRepository.saveAndFlush(p);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already predicted this over");
        }
        return new PredictionResponse(p.getCycle(), p.getInnings(), p.getOverNo(), p.getBucket());

    }
    private Target nextOver(String matchId,Optional<Ball> last){
        if(last.isEmpty()){
            return new Target(1,1,0);
        }
        Ball l=last.get();
        int wickets = scoreboardService
                .getScoreboard(matchId, l.getCycle(), l.getInnings()).getWickets();
        boolean inningsOver= wickets>=SimulatorService.MAX_WICKETS;
        int over=l.getOverNo()+1;
        if(!inningsOver && over<SimulatorService.OVERS_PER_INNINGS){
            return new Target(l.getCycle(),l.getInnings(),over);
        }
        return l.getInnings() == 1
                ? new Target(l.getCycle(), 2, 0)
                : new Target(l.getCycle() + 1, 1, 0);

    }
    @Transactional
    public void scoreOver(String matchId,int cycle,int innings, int overNo){
        List<Prediction> pending=predictionRepository.findByMatchIdAndCycleAndInningsAndOverNoAndPointsIsNull(matchId,cycle,innings,overNo);
        if (pending.isEmpty()) return;
        int runs=ballRepository.findByMatchIdAndCycleAndInningsAndOverNo(matchId,cycle,innings,overNo).stream().mapToInt(b -> b.getRunsOffBat() + b.getExtraRuns()).sum();
        int actual = bucketOf(runs);
        for (Prediction p : pending) {
            p.setPoints(pointsFor(BUCKET.indexOf(p.getBucket()), actual));
        }
        predictionRepository.saveAll(pending);
    }
    public Map<String, Integer> nextOverInfo(String matchId) {
        Target t = nextOver(matchId, ballRepository.findTopByMatchIdOrderBySeqDesc(matchId));
        return Map.of("cycle", t.cycle(), "innings", t.innings(), "over", t.over());
    }
    private int bucketOf(int runs) {
        return runs <= 5 ? 0 : runs <= 10 ? 1 : 2;
    }

    private int pointsFor(int guess, int actual) {
        if (guess == actual) return 10;
        if (Math.abs(guess - actual) == 1) return 3;
        return 0;
    }
    @Transactional
    public void voidUnplayedOvers(String matchId, int cycle, int innings, int lastOverPlayed) {
        List<Prediction> stale = predictionRepository
                .findByMatchIdAndCycleAndInningsAndOverNoGreaterThanAndPointsIsNull(
                        matchId, cycle, innings, lastOverPlayed);
        stale.forEach(p -> p.setPoints(0));
        predictionRepository.saveAll(stale);
    }
    public List<LeaderboardEntry> leaderboard(String matchId){
        int currentCycle=ballRepository.findTopByMatchIdOrderBySeqDesc(matchId).map(Ball::getCycle).orElse(1);
        int fromCycle=1;
        Map<Long,Integer> totals=predictionRepository
                .findByMatchIdAndCycleGreaterThanEqualAndPointsIsNotNull(matchId, fromCycle)
                .stream()
                .collect(Collectors.groupingBy(Prediction::getUserId,
                        Collectors.summingInt(Prediction::getPoints)));
        Map<Long, String> names = userRepository.findAllById(totals.keySet()).stream()
                .collect(Collectors.toMap(User::getId, User::getName));
        List<Map.Entry<Long, Integer>> sorted = totals.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .toList();
        List<LeaderboardEntry> result = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            Long uid = sorted.get(i).getKey();
            result.add(new LeaderboardEntry(i + 1, uid, names.getOrDefault(uid, "Fan"), sorted.get(i).getValue()));
        }
        return result;
    }
}
