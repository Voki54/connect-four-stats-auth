package com.example.authservice.service;

import com.example.authservice.dto.UpdateStatisticsRequest;
import com.example.authservice.models.StatisticsServer;
import com.example.authservice.models.UserAuth;
import com.example.authservice.repository.UserAuthRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional
public class StatisticsService {

    private final UserAuthRepository userRepository;

    public UpdateStatisticsRequest getStatistics(String email) {
        UserAuth user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(email));

        StatisticsServer stats = user.getStatistics();

        return new UpdateStatisticsRequest(
                stats.getTotalGames(),
                stats.getWinsPlayer1(),
                stats.getWinsPlayer2(),
                stats.getDraws()
        );
    }

    public void updateStatistics(String email, UpdateStatisticsRequest request) {
        UserAuth user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(email));

        StatisticsServer stats = user.getStatistics();

        stats.setTotalGames(request.getTotalGames());
        stats.setWinsPlayer1(request.getWinsPlayer1());
        stats.setWinsPlayer2(request.getWinsPlayer2());
        stats.setDraws(request.getDraws());
    }
}

