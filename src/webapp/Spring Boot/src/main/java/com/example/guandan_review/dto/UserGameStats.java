package com.example.guandan_review.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserGameStats {
    private int totalGames;
    private int wins;
    private int totalScore;
    private int winRate;
    private int firstPlace;
}
