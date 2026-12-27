package com.example.AIOpen.Krikbuzz.match.dto;

import lombok.AllArgsConstructor;
import lombok.Data;


@AllArgsConstructor
@Data
public class Scoreboard {
    int runs;
    int wickets;
    String overs;
    Double runrate;
}
