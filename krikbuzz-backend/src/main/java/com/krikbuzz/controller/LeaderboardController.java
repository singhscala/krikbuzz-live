package com.krikbuzz.controller;

import com.krikbuzz.dto.prediction.LeaderboardResponse;
import com.krikbuzz.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/{matchId}/leaderboard")
    public List<LeaderboardResponse> getLeaderboard(
            @PathVariable String matchId
    ) {
        return leaderboardService.getLeaderboard(matchId);
    }

    @GetMapping("/global/leaderboard")
    public List<LeaderboardResponse> getGlobalLeaderboard() {
        return leaderboardService.getGlobalLeaderboard();
    }
}