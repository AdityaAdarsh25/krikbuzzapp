package com.example.AIOpen.Krikbuzz.match.service;


import com.example.AIOpen.Krikbuzz.match.dto.Scoreboard;
import com.example.AIOpen.Krikbuzz.match.entity.Ball;
import com.example.AIOpen.Krikbuzz.match.repository.BallRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class ScoreboardService {

    private final BallRepository ballRepository;

    public Scoreboard getScoreboard(String matchId,int cycle,int innings){
        List<Ball> balls= ballRepository.findByMatchIdAndCycleAndInnings(matchId,cycle,innings);
        int runs=0;
        int wickets=0;
        int legalBalls=0;
        for(Ball b: balls){
            runs+=b.getRunsOffBat()+ b.getExtraRuns();
            if(b.isWicket()){
                wickets+=1;
            }
            if(b.isLegal()){
                legalBalls+=1;
            }
        }
        String overs = (legalBalls / 6) + "." + (legalBalls % 6);
        double runRate = legalBalls == 0
                ? 0.0
                : Math.round(runs / (legalBalls / 6.0) * 100) / 100.0;
        return new Scoreboard(runs, wickets, overs, runRate);
    }

    public Scoreboard getCurrentScoreboard(String matchId){
        Optional<Ball> last=ballRepository.findTopByMatchIdOrderBySeqDesc(matchId);
        if (last.isEmpty()) {
            return new Scoreboard(0, 0, "0.0", 0.0);
        }
        Ball ball=last.get();
        return getScoreboard(matchId,ball.getCycle(),ball.getInnings());
    }


}
