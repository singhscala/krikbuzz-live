package com.krikbuzz.service;

import com.krikbuzz.dto.match.ScoreboardResponse;

public interface ScoreboardService {

    ScoreboardResponse getScoreboard(String matchId);
}
