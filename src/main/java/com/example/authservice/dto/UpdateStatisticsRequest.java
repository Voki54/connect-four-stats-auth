package com.example.authservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateStatisticsRequest {
    private int totalGames;
    private int winsPlayer1;
    private int winsPlayer2;
    private int draws;
}

