package com.example.AIOpen.Krikbuzz.match.service;

import com.example.AIOpen.Krikbuzz.match.entity.Ball;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

@Component
public class TemplateCommentary {

    private static final String[] WICKET = {
            "OUT! {bowler} gets {batter}, and the batter has to walk back.",
            "HE'S GONE! {batter} has to walk back"
    };
    private static final String[] FOUR  = { "Cracked away! {batter} finds the gap and sends it racing to the boundary for four.", "Pure timing from {batter}—no need to run, that’s four more to the total" };
    private static final String[] SIX   = { "High, handsome, and gone! {batter} launches that all the way into the crowd for a massive six", "Right out of the middle of the bat! It clears the ropes comfortably for six." };
    private static final String[] DOT   = { "Good delivery from {bowler}, and {batter} plays it back safely. No run.", "Solid defense from {batter}—tight line by {bowler}, dot ball." };
    private static final String[] WIDE  = { "{bowler} misses the line there, giving away an extra run with a wide." };
    private static final String[] ONE   = { "{batter} tucks it away safely and picks up an easy single to rotate the strike","Quick thinking from {batter}, pushing it into space for a comfortable single"};
    private static final String[] TWO   = { "Nicely placed by {batter}! They take the first one hard and hustle back for two.","Good running between the wickets by {batter}, coming back comfortably for a couple of runs."};
    private static final String[] THREE = { "Timed well by {batter}! The ball slows down before the boundary, giving them plenty of time to race back for three"};
    private static final String[] NOBALL ={ "Oh, {bowler} has overstepped! No ball called, and a free hit is coming up.","That’s a no ball from {bowler}! Extra run conceded and a free hit on the way."};
    public String line(Ball b) {
        if (b.isWicket()) return pick(WICKET, b);

        if ("WIDE".equals(b.getExtraType())) return pick(WIDE, b);
        if ("NOBALL".equals(b.getExtraType())) return pick(NOBALL,b);

        return switch (b.getRunsOffBat()) {
            case 6 -> pick(SIX, b);
            case 4 -> pick(FOUR, b);
            case 1 -> pick(ONE, b);
            case 2 -> pick(TWO, b);
            case 3 -> pick(THREE, b);
            default -> pick(DOT, b);
        };
    }

    private String pick(String[] options, Ball b) {
        String t = options[ThreadLocalRandom.current().nextInt(options.length)];
        return t.replace("{bowler}", b.getBowler())
                .replace("{batter}", b.getBatter());
    }
}