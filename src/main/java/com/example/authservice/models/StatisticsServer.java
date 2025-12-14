package com.example.authservice.models;

import jakarta.persistence.*;
import lombok.*;

@Embeddable
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsServer {
    private int totalGames;
    private int winsPlayer1;
    private int winsPlayer2;
    private int draws;
}
