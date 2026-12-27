package com.krikbuzz.dto.match;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class ScoreboardResponse {

    private String matchId;
    private Integer currentCycle;
    private Integer inningsNumber;

    private String battingTeam;
    private String bowlingTeam;

    private Integer totalRuns;
    private Integer wickets;

    private String overs;
    private Double runRate;

    private String status;

    private List<InningsScoreResponse> innings;
}