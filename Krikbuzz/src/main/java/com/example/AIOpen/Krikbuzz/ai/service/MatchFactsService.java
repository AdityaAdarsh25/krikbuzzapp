package com.example.AIOpen.Krikbuzz.ai.service;

import com.example.AIOpen.Krikbuzz.match.dto.Scoreboard;
import com.example.AIOpen.Krikbuzz.match.entity.Ball;

import com.example.AIOpen.Krikbuzz.match.repository.BallRepository;
import com.example.AIOpen.Krikbuzz.match.service.ScoreboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class MatchFactsService {

    private final BallRepository ballRepository;
    private final ScoreboardService scoreboardService;

    public record Facts(String text, String topScorerLine, String topBowlerLine, String scoreLine) {}

    public Optional<Facts> build(String matchId) {
        Optional<Ball> last = ballRepository.findTopByMatchIdOrderBySeqDesc(matchId);
        if (last.isEmpty()) return Optional.empty();

        int cycle = last.get().getCycle();
        List<Ball> balls = ballRepository.findByMatchIdAndCycle(matchId, cycle);

        Map<String, int[]> bat = new TreeMap<>();    // runs, balls faced, fours, sixes
        Map<String, int[]> bowl = new TreeMap<>();   // wickets, runs conceded, legal balls

        for (Ball b : balls) {
            int[] x = bat.computeIfAbsent(b.getBatter(), k -> new int[4]);
            x[0] += b.getRunsOffBat();
            if (!"WIDE".equals(b.getExtraType())) x[1]++;
            if (b.getRunsOffBat() == 4) x[2]++;
            if (b.getRunsOffBat() == 6) x[3]++;

            int[] y = bowl.computeIfAbsent(b.getBowler(), k -> new int[3]);
            if (b.isWicket()) y[0]++;
            boolean chargedToBowler = !"BYE".equals(b.getExtraType()) && !"LEGBYE".equals(b.getExtraType());
            if (chargedToBowler) y[1] += b.getRunsOffBat() + b.getExtraRuns();
            if (b.isLegal()) y[2]++;
        }

        String topScorer = bat.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue()[0])).map(Map.Entry::getKey).orElse("-");
        int topRuns = bat.get(topScorer)[0];
        String topBowler = bowl.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue()[0])).map(Map.Entry::getKey).orElse("-");
        int topWkts = bowl.get(topBowler)[0];

        StringBuilder sb = new StringBuilder();
        sb.append("MATCH FACTS (current match, number ").append(cycle).append(")\n");
        String scoreLine = "";
        for (int inn = 1; inn <= 2; inn++) {
            Scoreboard s = scoreboardService.getScoreboard(matchId, cycle, inn);
            String line = "Innings " + inn + ": " + s.getRuns() + "/" + s.getWickets()
                    + " in " + s.getOvers() + " overs, run rate " + s.getRunrate();
            sb.append(line).append("\n");
            if (balls.stream().anyMatch(b -> b.getInnings() == last.get().getInnings())
                    && inn == last.get().getInnings()) scoreLine = line;
        }
        sb.append("Top scorer: ").append(topScorer).append(", ").append(topRuns).append(" runs\n");
        sb.append("Most wickets: ").append(topBowler).append(", ").append(topWkts).append(" wickets\n");
        sb.append("Batters (runs, balls faced, fours, sixes):\n");
        bat.forEach((n, v) -> sb.append("- ").append(n).append(": ").append(v[0]).append(", ")
                .append(v[1]).append(", ").append(v[2]).append(", ").append(v[3]).append("\n"));
        sb.append("Bowlers (wickets, runs conceded, legal balls):\n");
        bowl.forEach((n, v) -> sb.append("- ").append(n).append(": ").append(v[0]).append(", ")
                .append(v[1]).append(", ").append(v[2]).append("\n"));

        return Optional.of(new Facts(sb.toString(),
                "Top scorer: " + topScorer + ", " + topRuns + " runs",
                "Most wickets: " + topBowler + ", " + topWkts + " wickets",
                scoreLine));
    }
}