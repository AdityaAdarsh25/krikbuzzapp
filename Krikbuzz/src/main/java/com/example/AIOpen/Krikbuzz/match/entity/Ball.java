package com.example.AIOpen.Krikbuzz.match.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "balls",
        uniqueConstraints = @UniqueConstraint(columnNames = { "matchId", "seq" }))
public class Ball {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String matchId;
    private long seq;           // never resets
    private int cycle;
    private int innings;
    private int overNo;
    private int ballInOver;
    private String batter;
    private String bowler;
    private int runsOffBat;
    private String extraType;   // null, WIDE, NOBALL, BYE, LEGBYE
    private int extraRuns;
    private boolean wicket;
    private boolean legal;      // does it count towards the over?
    private String commentary;  // null at first, filled in later
    private Instant createdAt;
}