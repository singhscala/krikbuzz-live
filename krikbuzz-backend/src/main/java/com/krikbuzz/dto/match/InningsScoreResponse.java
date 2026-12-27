
package com.krikbuzz.dto.match;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class InningsScoreResponse {

    private Integer inningsNumber;
    private String battingTeam;
    private String bowlingTeam;

    private Integer totalRuns;
    private Integer wickets;

    private String overs;
    private Double runRate;

    private String status;
}
