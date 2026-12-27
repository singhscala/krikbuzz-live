package com.krikbuzz.service;

import com.krikbuzz.dto.prediction.LeaderboardResponse;
import java.util.List;

public interface LeaderboardService {

    List<LeaderboardResponse> getLeaderboard(String matchId);
    List<LeaderboardResponse> getGlobalLeaderboard();
}
