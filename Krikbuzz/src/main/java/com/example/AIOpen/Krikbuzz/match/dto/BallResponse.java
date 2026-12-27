package com.example.AIOpen.Krikbuzz.match.dto;

import com.example.AIOpen.Krikbuzz.match.entity.Ball;

public record BallResponse(
        String type,
        long seq,
        int cycle,
        int innings,
        int overNo,
        int ballInOver,
        String batter,
        String bowler,
        int runsOffBat,
        String extraType,
        int extraRuns,
        boolean wicket,
        boolean legal,
        String commentary
) {
    public static BallResponse from(Ball b) {
        return new BallResponse(
                "ball",
                b.getSeq(),
                b.getCycle(),
                b.getInnings(),
                b.getOverNo(),
                b.getBallInOver(),
                b.getBatter(),
                b.getBowler(),
                b.getRunsOffBat(),
                b.getExtraType(),
                b.getExtraRuns(),
                b.isWicket(),
                b.isLegal(),
                b.getCommentary()
        );
    }
}