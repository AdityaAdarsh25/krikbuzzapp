package com.example.AIOpen.Krikbuzz.match.service;

import com.example.AIOpen.Krikbuzz.match.repository.BallRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class RetentionService {
    private static final String MATCH_ID = "demo";
    private static final int KEEP_CYCLES = 50;

    private final BallRepository ballRepository;

    @Scheduled(cron = "0 0 * * * *")   // top of every hour
    public void trim() {
        ballRepository.findTopByMatchIdOrderBySeqDesc(MATCH_ID).ifPresent(last -> {
            int cutoff =  last.getCycle() - KEEP_CYCLES + 1;
            if (cutoff > 1) {
                ballRepository.deleteOlderThanCycle(MATCH_ID, cutoff);
            }
        });
    }

}
