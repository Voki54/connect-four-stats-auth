package com.example.authservice.controller;

import com.example.authservice.dto.UpdateStatisticsRequest;
import com.example.authservice.security.CustomUserDetails;
import com.example.authservice.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping
    public ResponseEntity<UpdateStatisticsRequest> getStatistics(
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return ResponseEntity.ok(
                statisticsService.getStatistics(user.getUsername())
        );
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateStatistics(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestBody UpdateStatisticsRequest request
    ) {
        statisticsService.updateStatistics(user.getUsername(), request);
    }
}

