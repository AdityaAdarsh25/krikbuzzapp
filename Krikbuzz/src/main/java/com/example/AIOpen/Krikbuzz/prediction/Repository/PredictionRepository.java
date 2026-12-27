package com.example.AIOpen.Krikbuzz.prediction.Repository;

import com.example.AIOpen.Krikbuzz.prediction.entity.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction,Long> {
    List<Prediction> findByMatchIdAndCycleAndInningsAndOverNoAndPointsIsNull(
            String matchId, int cycle, int innings, int overNo);

    List<Prediction> findByMatchIdAndCycleGreaterThanEqualAndPointsIsNotNull(
            String matchId, int cycle);

    List<Prediction> findByMatchIdAndCycleAndInningsAndOverNoGreaterThanAndPointsIsNull(
            String matchId, int cycle, int innings, int overNo);
}
