package com.krikbuzz.controller;

import com.krikbuzz.dto.match.ScoreboardResponse;
import com.krikbuzz.service.ScoreboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class ScoreboardController {

    private final ScoreboardService scoreboardService;

    @GetMapping("/{matchId}/scoreboard")
    public ScoreboardResponse getScoreboard(
            @PathVariable String matchId) {

        return scoreboardService.getScoreboard(matchId);
    }
}
