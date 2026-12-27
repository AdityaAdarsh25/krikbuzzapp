package com.example.AIOpen.Krikbuzz.match.repository;

import com.example.AIOpen.Krikbuzz.match.entity.Ball;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BallRepository extends JpaRepository<Ball,Long> {

    // Reconnect replay and GET /balls?since=: every ball after seq, in order
    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeqAsc(String matchId, long seq);

    // Scoreboard: all balls of one innings of one loop
    List<Ball> findByMatchIdAndCycleAndInnings(String matchId, int cycle, int innings);

    // Simulator: the latest ball, so seq continues after a restart
    Optional<Ball> findTopByMatchIdOrderBySeqDesc(String matchId);

    // Working out an Over's runs, for predictions
    List<Ball> findByMatchIdAndCycleAndInningsAndOverNo(String matchId, int cycle, int innings, int overNo);

    @Modifying
    @Transactional
    @Query("DELETE FROM Ball b WHERE b.matchId = :matchId AND b.cycle < :cycle")
    int deleteOlderThanCycle(@Param("matchId") String matchId, @Param("cycle") int cycle);

    List<Ball> findByMatchIdAndCycle(String matchId, int cycle);

    List<Ball> findTop50ByMatchIdOrderBySeqDesc(String matchId);
}
