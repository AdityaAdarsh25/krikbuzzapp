package com.example.AIOpen.Krikbuzz.prediction.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "predictions",
        uniqueConstraints = @UniqueConstraint(
                columnNames = { "user_id", "match_id", "cycle", "innings", "over_no" }))
public class Prediction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String matchId;
    private int cycle;
    private int innings;
    private int overNo;
    private String bucket;
    private Integer points;     // null until the over is scored
    private Instant createdAt;
}
