package com.krikbuzz.dto.match;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MatchResponse {

    private String id;
    private String name;
    private String team1;
    private String team2;
    private String status;
    private Integer currentInnings;
}
