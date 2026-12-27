package com.example.AIOpen.Krikbuzz.match.service;

import com.example.AIOpen.Krikbuzz.ai.service.CommentaryService;
import com.example.AIOpen.Krikbuzz.match.dto.BallResponse;
import com.example.AIOpen.Krikbuzz.match.entity.Ball;
import com.example.AIOpen.Krikbuzz.match.entity.Match;
import com.example.AIOpen.Krikbuzz.match.repository.BallRepository;
import com.example.AIOpen.Krikbuzz.match.repository.MatchRepository;
import com.example.AIOpen.Krikbuzz.match.websocket.BallWebSocketHandler;
import com.example.AIOpen.Krikbuzz.prediction.service.PredictionService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class SimulatorService {

    private final BallWebSocketHandler handler;
    private static final String MATCH_ID = "demo";
    public static final int OVERS_PER_INNINGS = 5;
    public static final int MAX_WICKETS = 10;
    private static final String[] BATTERS = {"Rohit", "Gill", "Kohli", "Pant", "Hardik"};
    private static final String[] BOWLERS = {"Starc", "Cummins", "Hazlewood", "Zampa", "Maxwell"};

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final ScoreboardService scoreboardService;
    private final TemplateCommentary templateCommentary;
    private final PredictionService predictionService;
    private final CommentaryService commentaryService;

    private record Position(long seq, int cycle, int innings, int overNo, int ballInOver) {}

    @PostConstruct
    void ensureMatchExists() {
        if (!matchRepository.existsById(MATCH_ID)) {
            Match m = new Match();
            m.setId(MATCH_ID);
            m.setTeamA("India");
            m.setTeamB("Australia");
            m.setStatus("LIVE");
            matchRepository.save(m);
        }
    }

    @Scheduled(fixedDelay = 3000)
    public void tick() {
        bowlnextBall();

    }
    public synchronized Ball bowlnextBall(){
        Optional<Ball> last = ballRepository.findTopByMatchIdOrderBySeqDesc(MATCH_ID);
        Position p = last.map(this::nextPosition).orElse(new Position(1, 1, 1, 0, 0));

        Ball ball = new Ball();
        ball.setMatchId(MATCH_ID);
        ball.setSeq(p.seq());
        ball.setCycle(p.cycle());
        ball.setInnings(p.innings());
        ball.setOverNo(p.overNo());
        ball.setBallInOver(p.ballInOver());
        ball.setBatter(BATTERS[ThreadLocalRandom.current().nextInt(BATTERS.length)]);
        ball.setBowler(BOWLERS[p.overNo() % BOWLERS.length]);
        ball.setCreatedAt(Instant.now());
        applyOutcome(ball);
        ball.setCommentary(templateCommentary.line(ball));
        ballRepository.save(ball);
        Ball saved = ballRepository.save(ball);
        handler.broadcast(MATCH_ID, BallResponse.from(saved));
        last.ifPresent(l -> {
            boolean inningsChanged = l.getCycle() != saved.getCycle()
                    || l.getInnings() != saved.getInnings();
            boolean overChanged = inningsChanged || l.getOverNo() != saved.getOverNo();

            if (overChanged) {
                try {
                    predictionService.scoreOver(MATCH_ID, l.getCycle(), l.getInnings(), l.getOverNo());
                    if (inningsChanged) {
                        predictionService.voidUnplayedOvers(
                                MATCH_ID, l.getCycle(), l.getInnings(), l.getOverNo());
                    }
                } catch (Exception e) {
                    System.err.println("Scoring failed: " + e);
                }
            }
        });
        commentaryService.upgradeLater(saved);                   // fire and forget, returns at once
        return saved;
    }


    private Position nextPosition(Ball l) {
        int legalInOver = l.getBallInOver() + (l.isLegal() ? 1 : 0);
        int over = l.getOverNo();
        if (legalInOver == 6) {
            over++;
            legalInOver = 0;
        }

        int wickets = scoreboardService
                .getScoreboard(MATCH_ID, l.getCycle(), l.getInnings()).getWickets();
        boolean inningsOver = over >= OVERS_PER_INNINGS || wickets >= MAX_WICKETS;

        long seq = l.getSeq() + 1;
        if (!inningsOver) {
            return new Position(seq, l.getCycle(), l.getInnings(), over, legalInOver);
        }
        if (l.getInnings() == 1) {
            return new Position(seq, l.getCycle(), 2, 0, 0);
        }
        return new Position(seq, l.getCycle() + 1, 1, 0, 0);
    }

    private void applyOutcome(Ball b) {
        int roll = ThreadLocalRandom.current().nextInt(100);
        b.setRunsOffBat(0);
        b.setExtraRuns(0);
        b.setExtraType(null);
        b.setWicket(false);
        b.setLegal(true);

        if (roll < 5) {                       // wicket
            b.setWicket(true);
        } else if (roll < 9) {                // wide
            b.setExtraType("WIDE");
            b.setExtraRuns(1);
            b.setLegal(false);
        } else if (roll < 11) {               // no-ball
            b.setExtraType("NOBALL");
            b.setExtraRuns(1);
            b.setLegal(false);
        } else if (roll < 13) {               // bye
            b.setExtraType("BYE");
            b.setExtraRuns(1);
        } else {                              // runs off the bat
            int r = ThreadLocalRandom.current().nextInt(100);
            b.setRunsOffBat(r < 35 ? 0 : r < 65 ? 1 : r < 77 ? 2 : r < 79 ? 3 : r < 91 ? 4 : 6);
        }
    }
}



