package com.krikbuzz.dto.prediction;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LeaderboardResponse {

    private Long userId;
    private String name;
    private Integer totalPoints;
    private Integer correctPredictions;
}
