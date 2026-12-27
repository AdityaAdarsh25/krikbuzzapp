package com.example.AIOpen.Krikbuzz.ai.service;

import com.example.AIOpen.Krikbuzz.match.entity.Ball;
import com.example.AIOpen.Krikbuzz.match.repository.BallRepository;
import com.example.AIOpen.Krikbuzz.match.service.TemplateCommentary;
import com.example.AIOpen.Krikbuzz.match.websocket.BallWebSocketHandler;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class CommentaryService {

    private static final int MAX_CALLS_PER_MINUTE = 4;

    private static final String SYSTEM_PROMPT = """
            You are a lively cricket commentator.
            Write EXACTLY one short, punchy sentence (max 20 words) describing the ball.
            No quotes, no hashtags, no emojis, no extra lines.
            """;

    private final LlmService llmService;
    private final BallRepository ballRepository;
    private final BallWebSocketHandler handler;

    // 2 workers, queue of 10, extra work is dropped instead of piling up
    private final ExecutorService pool = new ThreadPoolExecutor(
            2, 2, 0, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(10),
            new ThreadPoolExecutor.DiscardPolicy());

    private final Deque<Instant> recentCalls = new ArrayDeque<>();

    public void upgradeLater(Ball ball) {
        pool.execute(() -> upgrade(ball));
    }

    private void upgrade(Ball ball) {
        try {
            if (!underBudget()) return;

            Optional<String> line = llmService
                    .complete(SYSTEM_PROMPT, describe(ball))
                    .map(this::cleanOneLine);
            if (line.isEmpty()) return;

            ballRepository.findById(ball.getId()).ifPresent(b -> {
                b.setCommentary(line.get());
                ballRepository.save(b);
            });
            handler.broadcastCommentary(ball.getMatchId(), ball.getSeq(), line.get());
        } catch (Exception e) {
            System.err.println("Commentary upgrade failed: " + e);
        }
    }

    private synchronized boolean underBudget() {
        Instant now = Instant.now();
        while (!recentCalls.isEmpty() && recentCalls.peekFirst().isBefore(now.minusSeconds(60))) {
            recentCalls.pollFirst();
        }
        if (recentCalls.size() >= MAX_CALLS_PER_MINUTE) return false;
        recentCalls.addLast(now);
        return true;
    }

    private String describe(Ball ball) {
        return String.format(
                "Innings %d | Over %d.%d | Bowler: %s | Batter: %s | Runs off bat: %d | Extra: %s (%d) | Wicket: %s",
                ball.getInnings(),
                ball.getOverNo(),
                ball.getBallInOver(),
                ball.getBowler(),
                ball.getBatter(),
                ball.getRunsOffBat(),
                ball.getExtraType() != null ? ball.getExtraType() : "NONE",
                ball.getExtraRuns(),
                ball.isWicket()
        );
    }

    private String cleanOneLine(String raw) {
        String line = raw.replaceAll("[\\r\\n]+", " ").trim();
        return line.length() > 140 ? line.substring(0, 140).trim() : line;
    }

    @PreDestroy
    void shutdown() {
        pool.shutdown();
    }
}

