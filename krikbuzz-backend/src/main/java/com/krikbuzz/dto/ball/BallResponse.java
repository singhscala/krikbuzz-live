
package com.krikbuzz.dto.ball;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BallResponse {

    private Long seq;
    private Integer cycleNumber;
    private Integer inningsNumber;
    private Integer overNumber;
    private Integer ballNumber;

    private String batter;
    private String bowler;

    private Integer batterRuns;
    private Integer extraRuns;
    private Integer totalRuns;

    private String extraType;

    private boolean legal;
    private boolean wicket;
    private String wicketType;
}
